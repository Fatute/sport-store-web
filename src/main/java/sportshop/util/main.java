import sportshop.util.DBConnection;
import java.sql.Connection;

public static void main(String[] args) {
    try {
        Connection conn = DBConnection.getConnection();

        System.out.println("Database connected!");

        conn.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
}