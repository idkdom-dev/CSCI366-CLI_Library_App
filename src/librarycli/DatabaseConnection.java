package librarycli;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author caeden.francis
 */
public class DatabaseConnection {
    private static final Properties properties = new Properties();

    static {
        try (FileInputStream input =
                new FileInputStream("config/database.properties")) {
            properties.load(input);

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load database configuration.", e);
        }
    }
        
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            properties.getProperty("jdbcURL"),
            properties.getProperty("username"),
            properties.getProperty("password")
        );
    }
}
