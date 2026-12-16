package db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Program start hote hi tables banata hai.
 * Query fixed hai (user input nahi), isliye simple Statement kaafi hai.
 */
public class DatabaseSetup {

    public static void createTables() throws SQLException {
        // try-with-resources: Connection aur Statement apne aap close ho jate hain
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS students ("
              + " id INT PRIMARY KEY,"
              + " name VARCHAR(100) NOT NULL)");

            // Ek student ke kai subjects: one-to-many relation (FOREIGN KEY)
            // ON DELETE CASCADE: student delete hua to uske marks bhi delete
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS marks ("
              + " student_id INT NOT NULL,"
              + " subject VARCHAR(100) NOT NULL,"
              + " marks DOUBLE NOT NULL,"
              + " PRIMARY KEY (student_id, subject),"
              + " FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE)");
        }
    }
}
