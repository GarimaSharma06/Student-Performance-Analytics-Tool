package app;

import db.DatabaseSetup;
import java.sql.SQLException;
import ui.StudentMenu;

/**
 * Program yahin se start hota hai.
 * Iska kaam sirf do cheezein hain: database ready karna aur menu chalana.
 */
public class Main {

    public static void main(String[] args) {
        try {
            DatabaseSetup.createTables();   // tables nahi hain to ban jayengi
        } catch (SQLException e) {
            System.out.println("Database se connect nahi ho paya: " + e.getMessage());
            System.out.println("Check karo: MySQL chal raha hai, db.properties sahi hai,");
            System.out.println("aur connector jar 'lib' folder mein hai.");
            return;
        }
        new StudentMenu().start();
    }
}
