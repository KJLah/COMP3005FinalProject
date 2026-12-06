package app;

import models.FitnessGoal;
import models.HealthMetric;
import models.Member;
import models.MemberDashboard;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Person 1 - Member operations. All database work goes through Hibernate (ORM).
 *
 *  1. User Registration     -> registerMember
 *  2. Profile Management    -> updateProfile, addGoal, updateGoalStatus
 *  3. Health History        -> logHealthMetric, getHealthHistory
 *  4. Dashboard             -> getDashboard (reads the member_dashboard VIEW)
 *
 * Validation errors throw IllegalArgumentException with a user-friendly message.
 */
public class MemberService {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    // ---------------------------------------------------------------- helpers

    /** Runs work inside one transaction; rolls back on any error. */
    private <T> T inTransaction(Function<Session, T> work) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                T result = work.apply(session);
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    private static Member requireMember(Session session, int memberId) {
        Member m = session.get(Member.class, memberId);
        if (m == null) throw new IllegalArgumentException("No member with ID " + memberId + ".");
        return m;
    }

    private static boolean emailTaken(Session session, String email, Integer exceptMemberId) {
        int excluded = exceptMemberId == null ? -1 : exceptMemberId;
        Long count = session.createQuery(
                        "select count(m) from Member m where lower(m.email) = lower(:email) and m.memberId <> :id",
                        Long.class)
                .setParameter("email", email)
                .setParameter("id", excluded)
                .getSingleResult();
        return count > 0;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    private static void validateEmail(String email) {
        if (!EMAIL.matcher(email).matches())
            throw new IllegalArgumentException("'" + email + "' is not a valid email address.");
    }

    private static void validateDob(LocalDate dob) {
        if (dob != null && !dob.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Date of birth must be in the past.");
    }

    // ------------------------------------------------------ 1. Registration

    public Member registerMember(String firstName, String lastName, String email,
                                 LocalDate dob, String gender, String phone) {
        String first = required(firstName, "First name");
        String last = required(lastName, "Last name");
        String mail = required(email, "Email").toLowerCase();
        validateEmail(mail);
        validateDob(dob);

        return inTransaction(session -> {
            if (emailTaken(session, mail, null))
                throw new IllegalArgumentException("A member with email " + mail + " already exists.");
            Member m = new Member(first, last, mail, dob, gender, phone);
            session.persist(m);                       // INSERT INTO Member ...
            return m;
        });
    }

    /** Simple "login": find a member by email (case-insensitive). */
    public Member findByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Member m where lower(m.email) = lower(:e)", Member.class)
                    .setParameter("e", email == null ? "" : email.trim())
                    .uniqueResult();
        }
    }

    // ------------------------------------------------ 2. Profile Management

    /** Updates personal details. Pass null for any field you want to keep unchanged. */
    public Member updateProfile(int memberId, String firstName, String lastName, String email,
                                LocalDate dob, String gender, String phone) {
        return inTransaction(session -> {
            Member m = requireMember(session, memberId);
            if (firstName != null) m.setFirstName(required(firstName, "First name"));
            if (lastName != null) m.setLastName(required(lastName, "Last name"));
            if (email != null) {
                String mail = required(email, "Email").toLowerCase();
                validateEmail(mail);
                if (emailTaken(session, mail, memberId))
                    throw new IllegalArgumentException("Email " + mail + " is already used by another member.");
                m.setEmail(mail);
            }
            if (dob != null) { validateDob(dob); m.setDateOfBirth(dob); }
            if (gender != null) m.setGender(gender);
            if (phone != null) m.setPhone(phone);
            return m;                                 // UPDATE happens automatically on commit (dirty checking)
        });
    }

    public FitnessGoal addGoal(int memberId, String goalType, double targetValue, LocalDate targetDate) {
        String type = required(goalType, "Goal type");
        if (targetValue <= 0) throw new IllegalArgumentException("Target value must be greater than 0.");
        if (targetDate != null && !targetDate.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Target date must be in the future.");

        return inTransaction(session -> {
            Member m = requireMember(session, memberId);
            FitnessGoal g = new FitnessGoal(m, type, targetValue, targetDate);
            session.persist(g);
            return g;
        });
    }

    public FitnessGoal updateGoalStatus(int memberId, int goalId, String newStatus) {
        if (!List.of(FitnessGoal.ACTIVE, FitnessGoal.ACHIEVED, FitnessGoal.CANCELLED).contains(newStatus))
            throw new IllegalArgumentException("Status must be Active, Achieved or Cancelled.");
        return inTransaction(session -> {
            FitnessGoal g = session.get(FitnessGoal.class, goalId);
            // members may only edit their OWN goals (role/data separation)
            if (g == null || !g.getMember().getMemberId().equals(memberId))
                throw new IllegalArgumentException("You have no goal with ID " + goalId + ".");
            g.setStatus(newStatus);
            return g;
        });
    }

    public List<FitnessGoal> getGoals(int memberId, boolean activeOnly) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            requireMember(session, memberId);
            return session.createQuery(
                            "from FitnessGoal g where g.member.memberId = :id"
                                    + (activeOnly ? " and g.status = 'Active'" : "")
                                    + " order by g.goalId", FitnessGoal.class)
                    .setParameter("id", memberId)
                    .getResultList();
        }
    }

    // ---------------------------------------------------- 3. Health History

    /** Always INSERTS a new time-stamped entry; old entries are never overwritten. */
    public HealthMetric logHealthMetric(int memberId, Double weight, Double height,
                                        Integer heartRate, Double bodyFat) {
        if (weight == null && height == null && heartRate == null && bodyFat == null)
            throw new IllegalArgumentException("Enter at least one measurement.");
        if (weight != null && (weight <= 0 || weight > 400))
            throw new IllegalArgumentException("Weight must be between 0 and 400 kg.");
        if (height != null && (height <= 0 || height > 260))
            throw new IllegalArgumentException("Height must be between 0 and 260 cm.");
        if (heartRate != null && (heartRate < 20 || heartRate > 250))
            throw new IllegalArgumentException("Heart rate must be between 20 and 250 bpm.");
        if (bodyFat != null && (bodyFat < 1 || bodyFat > 70))
            throw new IllegalArgumentException("Body fat must be between 1 and 70%.");

        return inTransaction(session -> {
            Member m = requireMember(session, memberId);
            LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
            // partial key is recorded_at: two entries in the same second would clash
            if (session.get(HealthMetric.class, new models.HealthMetricId(memberId, now)) != null)
                throw new IllegalArgumentException("An entry was just recorded this second; try again.");
            HealthMetric hm = new HealthMetric(m, now, weight, height, heartRate, bodyFat);
            session.persist(hm);
            return hm;
        });
    }

    public List<HealthMetric> getHealthHistory(int memberId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            requireMember(session, memberId);
            return session.createQuery(
                            "from HealthMetric h where h.member.memberId = :id order by h.id.recordedAt desc",
                            HealthMetric.class)
                    .setParameter("id", memberId)
                    .getResultList();
        }
    }

    // ---------------------------------------------------------- 4. Dashboard

    /** Reads the member's row from the member_dashboard VIEW. */
    public MemberDashboard getDashboard(int memberId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            requireMember(session, memberId);
            MemberDashboard d = session.get(MemberDashboard.class, memberId);
            if (d == null) throw new IllegalStateException("Dashboard view returned no row.");
            return d;
        }
    }
}