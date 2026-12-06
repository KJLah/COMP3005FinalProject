package app;

import models.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;

/**
 * Sample data for the scheduling tables (TrainerAvailability, ClassRegistration), inserted through Hibernate.
 * Runs after DataSeeder.seedAdminData() and only once (skips if availability already exists).
 */
public class SchedulingSeeder {

    public static void seedSchedulingData() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(a) FROM TrainerAvailability a", Long.class).getSingleResult();
            if (count > 0) {
                System.out.println("Scheduling data already seeded");
                return;
            }
            Trainer maya = findTrainer(session, "maya@fitnessclub.com");
            Trainer max = findTrainer(session, "max@fitnessclub.com");
            Trainer rana = findTrainer(session, "rana@fitnessclub");
            if (maya == null || max == null || rana == null) {
                System.out.println("Scheduling seed skipped: sample trainers not found");
                return;
            }
            Transaction tx = session.beginTransaction();

            // Specialties (dirty checking: Hibernate UPDATEs these on commit)
            maya.setSpecialty("Yoga");
            max.setSpecialty("Cardio");
            rana.setSpecialty("Strength");

            // Availability windows (none overlap for the same trainer, so the trigger accepts them)
            session.persist(new TrainerAvailability(maya, at(2026, 12, 10, 8, 0), at(2026, 12, 10, 13, 0)));
            session.persist(new TrainerAvailability(maya, at(2026, 12, 11, 8, 0), at(2026, 12, 11, 12, 0)));
            session.persist(new TrainerAvailability(maya, at(2026, 12, 12, 14, 0), at(2026, 12, 12, 18, 0)));
            session.persist(new TrainerAvailability(max, at(2026, 12, 10, 12, 0), at(2026, 12, 10, 20, 0)));
            session.persist(new TrainerAvailability(max, at(2026, 12, 12, 9, 0), at(2026, 12, 12, 12, 0)));
            session.persist(new TrainerAvailability(rana, at(2026, 12, 11, 13, 0), at(2026, 12, 11, 19, 0)));

            // Class registrations (members 1-3 from DataSeeder, classes ordered by id)
            var members = session.createQuery("FROM Member m ORDER BY m.memberId", Member.class).setMaxResults(3).getResultList();
            var classes = session.createQuery("FROM GroupClass g ORDER BY g.classId", GroupClass.class).setMaxResults(3).getResultList();
            if (members.size() == 3 && classes.size() == 3) {
                session.persist(new ClassRegistration(members.get(1), classes.get(0))); // Sarah -> Morning Class
                session.persist(new ClassRegistration(members.get(1), classes.get(2))); // Sarah -> Lifting basics
                session.persist(new ClassRegistration(members.get(2), classes.get(1))); // Shahd -> Evening class
                session.persist(new ClassRegistration(members.get(2), classes.get(2))); // Shahd -> Lifting basics
            }
            tx.commit();
            System.out.println("Scheduling sample data seeded successfully using Hibernate");
        }
    }

    private static Trainer findTrainer(Session session, String email) {
        return session.createQuery("FROM Trainer t WHERE t.email = :e", Trainer.class)
                .setParameter("e", email).uniqueResult();
    }

    private static LocalDateTime at(int y, int mo, int d, int h, int mi) {
        return LocalDateTime.of(y, mo, d, h, mi);
    }
}
