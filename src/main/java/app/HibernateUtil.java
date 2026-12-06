package app;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory(){
        try {
            // Reads the settings (DB url, user, mapped entity classes) from src/main/resources/hibernate.cfg.xml
            Configuration configuration = new Configuration().configure("hibernate.cfg.xml");
            // Each teammate sets their own Postgres password in the DB_PASSWORD environment variable,
            // so no password is ever committed to the repo.
            String password = System.getenv("DB_PASSWORD");
            if (password != null) {
                configuration.setProperty("hibernate.connection.password", password);
            }
            return configuration.buildSessionFactory();
        } catch (Throwable ex){
            System.err.println("Initial SessionFactory failed: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
    public static SessionFactory getSessionFactory(){
        return sessionFactory;
    }

    public static void applyAdvancedSqlFeatures(){
        try(Session session = sessionFactory.openSession()){
            Transaction transaction = session.beginTransaction();
            session.createNativeMutationQuery("CREATE INDEX IF NOT EXISTS idx_ptsession_trainer_start ON ptsession(trainer_id, start_time)").executeUpdate();
            transaction.commit();
            System.out.println("Composite index verified on PTSession(trainer_id, start_time)");
        }
        applyAvailabilityOverlapTrigger(); // runs right after the index, every time the app starts
        createMemberDashboardView();
    }

    /**
     * Trigger on TrainerAvailability: rejects a new or updated window that overlaps another
     * window of the same trainer. Two windows overlap when newStart < oldEnd AND newEnd > oldStart.
     * Example: 09:00-12:00 and 11:00-13:00 overlap; 09:00-12:00 and 12:00-13:00 do not (touching is fine).
     *
     * Native SQL is used here because Hibernate has no annotation for triggers
     * The spec said it allows raw SQL, however "in limited cases where ORM support is impractical"
     * Safe to run on every startup: CREATE OR REPLACE / DROP IF EXISTS never fail if it already exists.
     */
    private static void applyAvailabilityOverlapTrigger(){
        // A PostgreSQL trigger has two parts learned in lecture 8:
        // 1) the trigger FUNCTION (PL/pgSQL code that does the check), and
        // 2) the TRIGGER itself, which says when to call the function.
        // In the function, NEW is the row being inserted/updated.
        // "a.availability_id <> NEW.availability_id" skips the row itself, so updating a window doesn't count as overlapping with its own old version.
        // RAISE EXCEPTION cancels the INSERT/UPDATE; Hibernate surfaces it as an exception in Java.
        String function =
                "CREATE OR REPLACE FUNCTION prevent_availability_overlap() RETURNS TRIGGER AS $$\n" +
                "BEGIN\n" +
                "    IF EXISTS (SELECT 1 FROM traineravailability a\n" +
                "               WHERE a.trainer_id = NEW.trainer_id\n" +
                "                 AND a.availability_id <> NEW.availability_id\n" +
                "                 AND NEW.start_time < a.end_time\n" +
                "                 AND NEW.end_time > a.start_time) THEN\n" +
                "        RAISE EXCEPTION 'Trainer % already has availability overlapping % - %',\n" +
                "            NEW.trainer_id, NEW.start_time, NEW.end_time;\n" +
                "    END IF;\n" +
                "    RETURN NEW;\n" +
                "END;\n" +
                "$$ LANGUAGE plpgsql";
        try(Session session = sessionFactory.openSession()){
            Transaction transaction = session.beginTransaction();
            session.createNativeMutationQuery(function).executeUpdate(); // 1) create/replace the function
            // 2) Postgres has no "CREATE OR REPLACE TRIGGER" before v14, so drop it first, then create it.
            //    BEFORE INSERT OR UPDATE: check every row before it is saved. FOR EACH ROW: once per row.
            session.createNativeMutationQuery("DROP TRIGGER IF EXISTS trg_availability_no_overlap ON traineravailability").executeUpdate();
            session.createNativeMutationQuery(
                    "CREATE TRIGGER trg_availability_no_overlap BEFORE INSERT OR UPDATE ON traineravailability " +
                    "FOR EACH ROW EXECUTE FUNCTION prevent_availability_overlap()").executeUpdate();
            transaction.commit();
            System.out.println("Trigger verified on TrainerAvailability (no overlapping windows)");
        }
    }
    public static void shutdown(){
        getSessionFactory().close();
    }
    // person 1 - VIEW member_dashboard (SQL kept in resources/sql/member_dashboard_view.sql)
    private static void createMemberDashboardView(){
        try(Session session = sessionFactory.openSession()){
            Transaction transaction = session.beginTransaction();

            try {
                session.createNativeMutationQuery(loadSql("sql/member_dashboard_view.sql")).executeUpdate();
                transaction.commit();
                System.out.println("View member_dashboard created");
            } catch (Exception e) {
                transaction.rollback();
                System.out.println("Could not create view member_dashboard: " + e.getMessage());
            }
        }
    }

    private static String loadSql(String path){
        try(java.io.InputStream in = HibernateUtil.class.getClassLoader().getResourceAsStream(path)){
            if(in == null) throw new IllegalStateException("Missing file: " + path);

            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e){
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }
}

