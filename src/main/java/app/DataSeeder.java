package app;

import models.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DataSeeder {
    public static void seedAdminData() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long roomCount = session.createQuery("SELECT COUNT(r) FROM Room r", Long.class).getSingleResult();
            if (roomCount > 0) {
                System.out.println("Database already seeded");
                return;
            }
            Transaction transaction = session.beginTransaction();

            //Seed members and trainers
            Member M1 = new Member("Alice", "Smith", "alice@example.com");
            Member M2 = new Member("Sarah", "Marks", "sarah@example.com");
            Member M3 = new Member("Shahd", "Elsaman", "shahd@example.com");
            session.persist(M1);
            session.persist(M2);
            session.persist(M3);

            Trainer T1 = new Trainer("Maya", "Max", "maya@fitnessclub.com");
            Trainer T2 = new Trainer("Max", "Adam", "max@fitnessclub.com");
            Trainer T3 = new Trainer("Rana", "Jude", "rana@fitnessclub");
            session.persist(T1);
            session.persist(T2);
            session.persist(T3);

            Room R1 = new Room("Studio A", 20);
            Room R2 = new Room("Studio B", 45);
            Room R3 = new Room("Dance Hall A", 10);
            Room R4 = new Room("Private Class 1", 2);
            session.persist(R1);
            session.persist(R2);
            session.persist(R3);
            session.persist(R4);

            //Seed Equipment
            Equipment equipment1 = new Equipment(R3, "Barbell #1,", "Operational");
            Equipment equipment2 = new Equipment(R1, "Bench Press #2", "Under Maintenance");
            Equipment equipment3 = new Equipment(R2, "Spin Bike #4", "Operational");
            Equipment equipment4 = new Equipment(R1, "Treadmill #1", "Out of Service");
            session.persist(equipment1);
            session.persist(equipment2);
            session.persist(equipment3);
            session.persist(equipment4);

            //Seed Maintenance Log
            session.persist(new MaintenanceLog(equipment2, "Bench seat cushion torn", LocalDateTime.of(2026, 12, 1, 9, 30), "In Progress", null));
            session.persist(new MaintenanceLog(equipment4, "Resistance flywheel belt snapped", LocalDateTime.of(2026, 12, 2, 14, 15), "Open", null));
            session.persist(new MaintenanceLog(equipment1, "rubber padding replaced", LocalDateTime.of(2026, 11, 28, 11, 0), "Resolved", LocalDateTime.of(2026, 11, 30, 16, 0)));

            //Seed Group Classes and sample PT session
            session.persist(new GroupClass("Morning Class", T1, R1, LocalDateTime.of(2026, 12, 10, 9, 0), LocalDateTime.of(2026, 12, 10, 10, 10, 0), 18));
            session.persist(new GroupClass("Evening class", T2, R2, LocalDateTime.of(2026, 12, 10, 18, 0), LocalDateTime.of(2026, 12, 11, 16, 0), 9));
            session.persist(new GroupClass("Lifting basics classes", T3, R3, LocalDateTime.of(2026, 12, 11, 17, 0), LocalDateTime.of(2026, 12, 11, 18, 30), 6));
            session.persist(new PTSession(M1, T1, R4, LocalDateTime.of(2026, 12, 10, 9, 9), LocalDateTime.of(2026, 12, 10, 12, 10)));


            // Seed Invoices, Line Items and Payments
            Invoice invoice1 = new Invoice(M1, LocalDate.of(2026, 11, 10), new BigDecimal("130.58"), "Paid");
            Invoice invoice2 = new Invoice(M2, LocalDate.of(2023, 12, 17), new BigDecimal("80.00"), "Partially Paid");
            Invoice invoice3 = new Invoice(M3, LocalDate.of(2025, 9, 14), new BigDecimal("100.00"), "Partially Paid");
            session.persist(invoice1);
            session.persist(invoice2);
            session.persist(invoice3);

            session.persist(new InvoiceLineItem(invoice1, "Premium Membership", new BigDecimal("80.58")));
            session.persist(new InvoiceLineItem(invoice1, "One Personal Training Session", new BigDecimal("50.00")));
            session.persist(new InvoiceLineItem(invoice2, "2 Personal Training Sessions", new BigDecimal("80.00")));
            session.persist(new InvoiceLineItem(invoice3, "Monthly Studio Access", new BigDecimal("100.00")));

            session.persist(new Payment(invoice1, new BigDecimal("130.58"), "Card", LocalDateTime.of(2025, 12, 30, 10, 5)));
            session.persist(new Payment(invoice2, new BigDecimal("30.00"), "Cash", LocalDateTime.of(2023, 7, 29, 3, 9)));
            session.persist(new Payment(invoice3, new BigDecimal("77.00"), "Cash", LocalDateTime.of(2026, 5, 7, 2, 7)));

            transaction.commit();
            System.out.println("Admin Sample data seed successfully using Hibernate");

        }
     }

    public static void seedMemberData() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long goalCount = session.createQuery("SELECT COUNT(g) FROM FitnessGoal g", Long.class).getSingleResult();
            if (goalCount > 0) {
                return;
            }
            Transaction transaction = session.beginTransaction();

            Member alice = findByEmail(session, "alice@example.com");
            Member sarah = findByEmail(session, "sarah@example.com");
            Member shahd = findByEmail(session, "shahd@example.com");

            // Fill in the profile details the admin seed left empty
            alice.setDateOfBirth(LocalDate.of(1998, 4, 12)); alice.setGender("Female"); alice.setPhone("613-555-0101");
            sarah.setDateOfBirth(LocalDate.of(2001, 9, 30)); sarah.setGender("Female"); sarah.setPhone("613-555-0102");
            shahd.setDateOfBirth(LocalDate.of(2003, 1, 22)); shahd.setGender("Female"); shahd.setPhone("613-555-0103");

            Member omar = new Member("Omar", "Haddad", "omar@example.com", LocalDate.of(1995, 6, 5), "Male", "613-555-0104");
            Member lina = new Member("Lina", "Chen", "lina@example.com", LocalDate.of(2000, 11, 17), "Female", null);
            session.persist(omar);
            session.persist(lina);

            // Fitness goals
            session.persist(new FitnessGoal(alice, "Target Weight (kg)", 60.0, LocalDate.of(2027, 3, 1)));
            session.persist(new FitnessGoal(alice, "Body Fat (%)", 22.0, LocalDate.of(2027, 6, 1)));
            FitnessGoal achieved = new FitnessGoal(sarah, "Target Weight (kg)", 70.0, LocalDate.of(2026, 10, 1));
            achieved.setStatus(FitnessGoal.ACHIEVED);
            session.persist(achieved);
            session.persist(new FitnessGoal(shahd, "Resting Heart Rate (bpm)", 60.0, LocalDate.of(2027, 2, 15)));
            FitnessGoal cancelled = new FitnessGoal(omar, "Target Weight (kg)", 80.0, LocalDate.of(2027, 4, 30));
            cancelled.setStatus(FitnessGoal.CANCELLED);
            session.persist(cancelled);

            // Health history
            session.persist(new HealthMetric(alice, LocalDateTime.of(2026, 10, 1, 8, 0), 65.2, 165.0, 72, 26.5));
            session.persist(new HealthMetric(alice, LocalDateTime.of(2026, 11, 1, 8, 0), 63.8, 165.0, 70, 25.1));
            session.persist(new HealthMetric(alice, LocalDateTime.of(2026, 12, 1, 8, 0), 62.9, 165.0, 68, 24.3));
            session.persist(new HealthMetric(sarah, LocalDateTime.of(2026, 11, 15, 18, 30), 70.4, 172.0, 64, 21.0));
            session.persist(new HealthMetric(shahd, LocalDateTime.of(2026, 11, 20, 7, 45), 58.1, 160.0, 75, null));
            session.persist(new HealthMetric(omar, LocalDateTime.of(2026, 11, 25, 12, 0), 84.0, 180.0, 66, 19.8));





            transaction.commit();
            System.out.println("Member sample data seed successfully using Hibernate");
        }
    }

    private static Member findByEmail(Session session, String email){
        return session.createQuery("FROM Member m WHERE m.email = :email", Member.class)
                .setParameter("email", email)
                .getSingleResult();
    }

}

