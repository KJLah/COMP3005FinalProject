package app;

import models.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Person 2 - Trainer & Scheduling operations. All database work goes through Hibernate (entities + HQL).
 *
 *  Trainer: 1. Set Availability -> addAvailability / updateAvailability (overlap rejected by DB trigger)
 *           2. Schedule View -> viewTrainerSchedule
 *  Member:  3. PT Session Scheduling -> bookPTSession / reschedulePTSession / cancelPTSession
 *           4. Group Class Registration -> registerForClass
 *
 * Two time ranges overlap when  start1 < end2 AND end1 > start2  (touching ranges like 09-10 and 10-11 do not).
 */
public class SchedulingService {

    //     // 1. SET AVAILABILITY (Trainer)

    // Adds a new availability window. The trigger trg_availability_no_overlap rejects overlaps. 
    public void addAvailability(int trainerId, LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            System.out.println("FAILURE: End time must be after start time.");
            return;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Trainer trainer = session.get(Trainer.class, trainerId);
                if (trainer == null) {
                    System.out.println("FAILURE: Trainer #" + trainerId + " not found.");
                    tx.rollback();
                    return;
                }
                TrainerAvailability window = new TrainerAvailability(trainer, start, end);
                session.persist(window); // INSERT runs here -> the BEFORE INSERT trigger checks for overlap
                tx.commit();
                System.out.println("SUCCESS: Added availability #" + window.getAvailabilityId()
                        + " for " + trainer.getFullName() + ": " + start + " -> " + end);
            } catch (RuntimeException e) {
                tx.rollback();
                System.out.println("FAILURE: " + databaseMessage(e));
            }
        }
    }

    // Moves an existing window to a new time. The trigger also runs on UPDATE. 
    public void updateAvailability(int trainerId, int availabilityId, LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            System.out.println("FAILURE: End time must be after start time.");
            return;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                TrainerAvailability window = session.get(TrainerAvailability.class, availabilityId);
                // A trainer may only edit their own windows
                if (window == null || window.getTrainer().getTrainerId() != trainerId) {
                    System.out.println("FAILURE: Availability #" + availabilityId + " not found for trainer #" + trainerId + ".");
                    tx.rollback();
                    return;
                }
                window.setStartTime(start);
                window.setEndTime(end);
                session.flush(); // send the UPDATE now so a trigger error is caught here
                tx.commit();
                System.out.println("SUCCESS: Availability #" + availabilityId + " is now " + start + " -> " + end);
            } catch (RuntimeException e) {
                tx.rollback();
                System.out.println("FAILURE: " + databaseMessage(e));
            }
        }
    }

    // Lists a trainer's availability windows, using the @OneToMany collection on Trainer (lazy-loaded). 
    public void listAvailability(int trainerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Trainer trainer = session.get(Trainer.class, trainerId);
            if (trainer == null) {
                System.out.println("FAILURE: Trainer #" + trainerId + " not found.");
                return;
            }
            List<TrainerAvailability> windows = trainer.getAvailability(); // SELECT happens here (LAZY)
            System.out.println("\n--- Availability of " + trainer.getFullName() + " ---");
            if (windows.isEmpty()) {
                System.out.println("(no availability set)");
            }
            for (TrainerAvailability w : windows) {
                System.out.println("  #" + w.getAvailabilityId() + ": " + w.getStartTime() + " -> " + w.getEndTime());
            }
        }
    }

    // 2. SCHEDULE VIEW (Trainer)

    // Shows a trainer's upcoming (not cancelled) PT sessions and the classes they teach. 
    public void viewTrainerSchedule(int trainerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Trainer trainer = session.get(Trainer.class, trainerId);
            if (trainer == null) {
                System.out.println("FAILURE: Trainer #" + trainerId + " not found.");
                return;
            }
            LocalDateTime now = LocalDateTime.now();

            // JOIN FETCH loads the member and room in the same query (no extra query per session)
            List<PTSession> sessions = session.createQuery(
                            "SELECT pt FROM PTSession pt JOIN FETCH pt.member JOIN FETCH pt.room " +
                            "WHERE pt.trainer.trainerId = :t AND pt.status <> 'Cancelled' AND pt.endTime >= :now " +
                            "ORDER BY pt.startTime", PTSession.class)
                    .setParameter("t", trainerId)
                    .setParameter("now", now)
                    .getResultList();

            // Each row = [GroupClass, number of registered members]
            List<Object[]> classes = session.createQuery(
                            "SELECT gc, (SELECT COUNT(cr) FROM ClassRegistration cr WHERE cr.groupClass = gc) " +
                            "FROM GroupClass gc JOIN FETCH gc.room " +
                            "WHERE gc.trainer.trainerId = :t AND gc.endTime >= :now ORDER BY gc.startTime", Object[].class)
                    .setParameter("t", trainerId)
                    .setParameter("now", now)
                    .getResultList();

            System.out.println("\n========= Schedule of " + trainer.getFullName() + " =========");
            System.out.println("--- PT sessions ---");
            if (sessions.isEmpty()) {
                System.out.println("(no upcoming PT sessions)");
            }
            for (PTSession pt : sessions) {
                System.out.println("  Session #" + pt.getSessionId() + ": " + pt.getStartTime() + " -> " + pt.getEndTime()
                        + " | Member: " + pt.getMember().getFirstName() + " " + pt.getMember().getLastName()
                        + " | Room: " + pt.getRoom().getName());
            }
            System.out.println("--- Group classes ---");
            if (classes.isEmpty()) {
                System.out.println("(no upcoming classes)");
            }
            for (Object[] row : classes) {
                GroupClass gc = (GroupClass) row[0];
                long registered = (Long) row[1];
                System.out.println("  Class #" + gc.getClassId() + " '" + gc.getName() + "': " + gc.getStartTime()
                        + " -> " + gc.getEndTime() + " | Room: " + gc.getRoom().getName()
                        + " | Registered: " + registered + "/" + gc.getCapacity());
            }
        }
    }

    // 3. PT SESSION SCHEDULING (Member): book, reschedule, cancel

    // Books a PT session after checking availability and every kind of double-booking. 
    public void bookPTSession(int memberId, int trainerId, int roomId, LocalDateTime start, LocalDateTime end) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Member member = session.get(Member.class, memberId);
            Trainer trainer = session.get(Trainer.class, trainerId);
            Room room = session.get(Room.class, roomId);
            if (member == null || trainer == null || room == null) {
                System.out.println("FAILURE: Member, trainer or room not found.");
                tx.rollback();
                return;
            }
            String problem = checkPTSlot(session, member, trainer, room, start, end, null);
            if (problem != null) {
                System.out.println("FAILURE: " + problem);
                tx.rollback();
                return;
            }
            PTSession pt = new PTSession(member, trainer, room, start, end);
            session.persist(pt);
            tx.commit();
            System.out.println("SUCCESS: Booked PT session #" + pt.getSessionId() + " with " + trainer.getFullName()
                    + " in " + room.getName() + ", " + start + " -> " + end);
        }
    }

    // Moves a member's own session to a new time (and optionally a new room), with the same checks as booking. 
    public void reschedulePTSession(int memberId, int sessionId, LocalDateTime start, LocalDateTime end, Integer newRoomId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            PTSession pt = session.get(PTSession.class, sessionId);
            if (pt == null || pt.getMember().getMemberId() != memberId || "Cancelled".equals(pt.getStatus())) {
                System.out.println("FAILURE: You have no active PT session #" + sessionId + ".");
                tx.rollback();
                return;
            }
            Room room = (newRoomId == null) ? pt.getRoom() : session.get(Room.class, newRoomId);
            if (room == null) {
                System.out.println("FAILURE: Room #" + newRoomId + " not found.");
                tx.rollback();
                return;
            }
            // Pass the session's own id so it is not counted as a conflict with itself
            String problem = checkPTSlot(session, pt.getMember(), pt.getTrainer(), room, start, end, sessionId);
            if (problem != null) {
                System.out.println("FAILURE: " + problem);
                tx.rollback();
                return;
            }
            pt.setStartTime(start);   // Hibernate tracks these changes ("dirty checking")
            pt.setEndTime(end);       // and sends one UPDATE on commit, no SQL written by us
            pt.setRoom(room);
            tx.commit();
            System.out.println("SUCCESS: Session #" + sessionId + " moved to " + start + " -> " + end + " in " + room.getName());
        }
    }

    // Cancels a member's own session. The row is kept with status 'Cancelled' (history is not deleted). 
    public void cancelPTSession(int memberId, int sessionId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            PTSession pt = session.get(PTSession.class, sessionId);
            if (pt == null || pt.getMember().getMemberId() != memberId || "Cancelled".equals(pt.getStatus())) {
                System.out.println("FAILURE: You have no active PT session #" + sessionId + ".");
                tx.rollback();
                return;
            }
            pt.setStatus("Cancelled");
            tx.commit();
            System.out.println("SUCCESS: Session #" + sessionId + " cancelled.");
        }
    }

    /*
     * All the rules for a PT time slot. Returns null if the slot is OK, otherwise the reason it is not.
     * excludeSessionId = the session being rescheduled (ignored in the conflict checks), or null when booking.
     */
    private String checkPTSlot(Session session, Member member, Trainer trainer, Room room,
                               LocalDateTime start, LocalDateTime end, Integer excludeSessionId) {
        if (!end.isAfter(start)) {
            return "End time must be after start time.";
        }
        if (start.isBefore(LocalDateTime.now())) {
            return "Sessions cannot be booked in the past.";
        }
        // Rule 1: the session must fit completely inside one of the trainer's availability windows.
        // Uses the @OneToMany collection Trainer.availability and TrainerAvailability.covers().
        boolean available = trainer.getAvailability().stream().anyMatch(w -> w.covers(start, end));
        if (!available) {
            return trainer.getFullName() + " is not available during " + start + " -> " + end + ".";
        }
        int exclude = (excludeSessionId == null) ? -1 : excludeSessionId;

        // Rule 2: the trainer is not already in another PT session or teaching a class at that time
        long trainerPT = session.createQuery(
                        "SELECT COUNT(pt) FROM PTSession pt WHERE pt.trainer = :t AND pt.status <> 'Cancelled' " +
                        "AND pt.sessionId <> :ex AND pt.startTime < :end AND pt.endTime > :start", Long.class)
                .setParameter("t", trainer).setParameter("ex", exclude)
                .setParameter("start", start).setParameter("end", end).getSingleResult();
        long trainerClasses = session.createQuery(
                        "SELECT COUNT(gc) FROM GroupClass gc WHERE gc.trainer = :t " +
                        "AND gc.startTime < :end AND gc.endTime > :start", Long.class)
                .setParameter("t", trainer).setParameter("start", start).setParameter("end", end).getSingleResult();
        if (trainerPT + trainerClasses > 0) {
            return trainer.getFullName() + " is already booked at that time.";
        }

        // Rule 3: the room is not used by another PT session or a class at that time
        long roomPT = session.createQuery(
                        "SELECT COUNT(pt) FROM PTSession pt WHERE pt.room = :r AND pt.status <> 'Cancelled' " +
                        "AND pt.sessionId <> :ex AND pt.startTime < :end AND pt.endTime > :start", Long.class)
                .setParameter("r", room).setParameter("ex", exclude)
                .setParameter("start", start).setParameter("end", end).getSingleResult();
        long roomClasses = session.createQuery(
                        "SELECT COUNT(gc) FROM GroupClass gc WHERE gc.room = :r " +
                        "AND gc.startTime < :end AND gc.endTime > :start", Long.class)
                .setParameter("r", room).setParameter("start", start).setParameter("end", end).getSingleResult();
        if (roomPT + roomClasses > 0) {
            return "Room '" + room.getName() + "' is already booked at that time.";
        }

        // Rule 4: the member is not already in another PT session or a registered class at that time
        if (memberHasConflict(session, member, start, end, exclude)) {
            return "You already have a session or class at that time.";
        }
        return null;
    }

    // 4. GROUP CLASS REGISTRATION (Member)

    // Registers a member for a class if it is upcoming, not full, not a duplicate and fits their schedule. 
    public void registerForClass(int memberId, int classId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Member member = session.get(Member.class, memberId);
            GroupClass gc = session.get(GroupClass.class, classId);
            if (member == null || gc == null) {
                System.out.println("FAILURE: Member or class not found.");
                tx.rollback();
                return;
            }
            if (gc.getStartTime().isBefore(LocalDateTime.now())) {
                System.out.println("FAILURE: Class '" + gc.getName() + "' has already started.");
                tx.rollback();
                return;
            }
            // Duplicate check: look the registration up by its composite primary key
            if (session.get(ClassRegistration.class, new ClassRegistrationId(memberId, classId)) != null) {
                System.out.println("FAILURE: You are already registered for '" + gc.getName() + "'.");
                tx.rollback();
                return;
            }
            long registered = session.createQuery(
                            "SELECT COUNT(cr) FROM ClassRegistration cr WHERE cr.groupClass = :gc", Long.class)
                    .setParameter("gc", gc).getSingleResult();
            if (registered >= gc.getCapacity()) {
                System.out.println("FAILURE: Class '" + gc.getName() + "' is full (" + registered + "/" + gc.getCapacity() + ").");
                tx.rollback();
                return;
            }
            if (memberHasConflict(session, member, gc.getStartTime(), gc.getEndTime(), -1)) {
                System.out.println("FAILURE: You already have a session or class at that time.");
                tx.rollback();
                return;
            }
            session.persist(new ClassRegistration(member, gc));
            tx.commit();
            System.out.println("SUCCESS: Registered for '" + gc.getName() + "' (" + (registered + 1) + "/" + gc.getCapacity() + ").");
        }
    }

    // Lists upcoming classes with how many spots are left. 
    public void listUpcomingClasses() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Object[]> rows = session.createQuery(
                            "SELECT gc, (SELECT COUNT(cr) FROM ClassRegistration cr WHERE cr.groupClass = gc) " +
                            "FROM GroupClass gc JOIN FETCH gc.trainer JOIN FETCH gc.room " +
                            "WHERE gc.startTime >= :now ORDER BY gc.startTime", Object[].class)
                    .setParameter("now", LocalDateTime.now())
                    .getResultList();
            System.out.println("\n--- Upcoming group classes ---");
            if (rows.isEmpty()) {
                System.out.println("(no upcoming classes)");
            }
            for (Object[] row : rows) {
                GroupClass gc = (GroupClass) row[0];
                long registered = (Long) row[1];
                System.out.println("  Class #" + gc.getClassId() + " '" + gc.getName() + "': " + gc.getStartTime()
                        + " -> " + gc.getEndTime() + " | Trainer: " + gc.getTrainer().getFullName()
                        + " | Room: " + gc.getRoom().getName()
                        + " | Spots left: " + (gc.getCapacity() - registered) + "/" + gc.getCapacity());
            }
        }
    }

    // Lists a member's upcoming PT sessions and registered classes. 
    public void listMemberBookings(int memberId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            LocalDateTime now = LocalDateTime.now();
            List<PTSession> sessions = session.createQuery(
                            "SELECT pt FROM PTSession pt JOIN FETCH pt.trainer JOIN FETCH pt.room " +
                            "WHERE pt.member.memberId = :m AND pt.status <> 'Cancelled' AND pt.endTime >= :now " +
                            "ORDER BY pt.startTime", PTSession.class)
                    .setParameter("m", memberId).setParameter("now", now).getResultList();
            List<ClassRegistration> regs = session.createQuery(
                            "SELECT cr FROM ClassRegistration cr JOIN FETCH cr.groupClass gc " +
                            "WHERE cr.member.memberId = :m AND gc.endTime >= :now ORDER BY gc.startTime", ClassRegistration.class)
                    .setParameter("m", memberId).setParameter("now", now).getResultList();

            System.out.println("\n--- My upcoming PT sessions ---");
            if (sessions.isEmpty()) {
                System.out.println("(none)");
            }
            for (PTSession pt : sessions) {
                System.out.println("  Session #" + pt.getSessionId() + ": " + pt.getStartTime() + " -> " + pt.getEndTime()
                        + " | Trainer: " + pt.getTrainer().getFullName() + " | Room: " + pt.getRoom().getName());
            }
            System.out.println("--- My registered classes ---");
            if (regs.isEmpty()) {
                System.out.println("(none)");
            }
            for (ClassRegistration cr : regs) {
                GroupClass gc = cr.getGroupClass();
                System.out.println("  Class #" + gc.getClassId() + " '" + gc.getName() + "': "
                        + gc.getStartTime() + " -> " + gc.getEndTime());
            }
        }
    }

    // Lists all trainers (so a member can pick one when booking). 
    public void listTrainers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Trainer> trainers = session.createQuery("FROM Trainer t ORDER BY t.trainerId", Trainer.class).getResultList();
            System.out.println("\n--- Trainers ---");
            for (Trainer t : trainers) {
                System.out.println("  " + t);
            }
        }
    }

    // Helpers

    // True if the member has a PT session (other than excludeSessionId) or a registered class overlapping [start, end). 
    private boolean memberHasConflict(Session session, Member member, LocalDateTime start, LocalDateTime end, int excludeSessionId) {
        long pt = session.createQuery(
                        "SELECT COUNT(pt) FROM PTSession pt WHERE pt.member = :m AND pt.status <> 'Cancelled' " +
                        "AND pt.sessionId <> :ex AND pt.startTime < :end AND pt.endTime > :start", Long.class)
                .setParameter("m", member).setParameter("ex", excludeSessionId)
                .setParameter("start", start).setParameter("end", end).getSingleResult();
        long classes = session.createQuery(
                        "SELECT COUNT(cr) FROM ClassRegistration cr WHERE cr.member = :m " +
                        "AND cr.groupClass.startTime < :end AND cr.groupClass.endTime > :start", Long.class)
                .setParameter("m", member).setParameter("start", start).setParameter("end", end).getSingleResult();
        return pt + classes > 0;
    }

    /**
     * Digs the real database error out of Hibernate's exception chain,
     * e.g. the trigger's "Trainer 1 already has availability overlapping ..." message.
     */
    static String databaseMessage(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String msg = root.getMessage() == null ? root.toString() : root.getMessage();
        msg = msg.replaceFirst("^ERROR:\\s*", "");
        int lineBreak = msg.indexOf('\n'); // drop Postgres' "Where: PL/pgSQL function ..." detail lines
        return lineBreak > 0 ? msg.substring(0, lineBreak).trim() : msg.trim();
    }
}
