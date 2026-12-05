package app;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory(){
        try {
            return new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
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
    }
    public static void shutdown(){
        getSessionFactory().close();
    }
}
