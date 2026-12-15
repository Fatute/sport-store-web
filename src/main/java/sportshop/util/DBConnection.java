package sportshop.util;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static final String JNDI_NAME = "java:comp/env/jdbc/sportshop";
    private static DataSource dataSource;
    private static final Properties properties = new Properties();

    static {
        try {
            Context initCtx = new InitialContext();
            dataSource = (DataSource) initCtx.lookup(JNDI_NAME);
        } catch (Exception ignored) {
            dataSource = null;
        }

        try (InputStream input = DBConnection.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception e) {
            throw new RuntimeException("Khong the doc file db.properties", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource != null) {
            try {
                return dataSource.getConnection();
            } catch (SQLException ignored) {
            }
        }

        String url = properties.getProperty("DB_URL");
        String user = properties.getProperty("DB_USER");
        String password = properties.getProperty("DB_PASSWORD");

        if (url == null || url.isBlank()) {
            throw new SQLException("Chua cau hinh Connection Pool (context.xml) hoac db.properties");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
