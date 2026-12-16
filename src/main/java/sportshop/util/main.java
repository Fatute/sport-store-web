package sportshop.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Query;

public class main {
    public static void main(String[] args) {
        EntityManagerFactory emf = DBUtil.getEmFactory();

        try (EntityManager em = emf.createEntityManager()) {
            Query query = em.createNativeQuery("SELECT 1");
            Object result = query.getSingleResult();
            System.out.println("Database connected! Result: " + result);

        } catch (Exception e) {
            System.err.println("Kết nối thất bại!");
            e.printStackTrace();
        } finally {
            // Đóng Factory khi kết thúc chương trình
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        }
    }
}
