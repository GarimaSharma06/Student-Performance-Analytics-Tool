package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import util.AppPaths;

/**
 * Database connection banane ki ek hi jagah.
 * JDBC flow: URL + user + password -> DriverManager -> Connection
 */
public class DBConnection {

    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();

        // Password code mein likhne ke bajaye db.properties file se padhte hain
        try (InputStream in = new FileInputStream(AppPaths.config())) {
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("db.properties nahi mili. Ise project folder mein rakho: "
                    + AppPaths.config().getAbsolutePath());
        }

        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password"));
    }
}
