package dao;

import db.DBConnection;
import java.sql.*;
import java.util.*;
import model.Student;

/**
 * DAO (Data Access Object): saari SQL queries sirf is file mein hain.
 * PreparedStatement use kiya hai, '?' mein value alag se bind hoti hai,
 * isliye SQL Injection nahi ho sakta.
 */
public class StudentDAO implements Repository<Student, Integer> {

    @Override
    public void add(Student s) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);        // TRANSACTION: ya sab save ho, ya kuch bhi nahi
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO students (id, name) VALUES (?, ?)")) {
                    ps.setInt(1, s.getId());
                    ps.setString(2, s.getName());
                    ps.executeUpdate();
                }
                insertMarks(con, s);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public Student findById(Integer id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id, name FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;             // koi row nahi mili
                }
                Student s = new Student(rs.getInt("id"), rs.getString("name"));
                loadMarks(con, s);
                return s;
            }
        }
    }

    @Override
    public List<Student> findAll() throws SQLException {
        Map<Integer, Student> map = new LinkedHashMap<>();

        // LEFT JOIN: ek hi query mein students aur unke marks
        String sql = "SELECT s.id, s.name, m.subject, m.marks FROM students s "
                   + "LEFT JOIN marks m ON s.id = m.student_id ORDER BY s.id, m.subject";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {              // cursor ek-ek row aage badhta hai
                int id = rs.getInt("id");
                Student s = map.get(id);
                if (s == null) {
                    s = new Student(id, rs.getString("name"));
                    map.put(id, s);
                }
                String subject = rs.getString("subject");
                if (subject != null) {
                    s.addMarks(subject, rs.getDouble("marks"));
                }
            }
        }
        return new ArrayList<>(map.values());
    }

    @Override
    public boolean update(Student s) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE students SET name = ? WHERE id = ?")) {
                    ps.setString(1, s.getName());
                    ps.setInt(2, s.getId());
                    if (ps.executeUpdate() == 0) {   // aisa student hai hi nahi
                        con.rollback();
                        return false;
                    }
                }
                // Purane marks hata kar naye daal do (simple tarika)
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM marks WHERE student_id = ?")) {
                    ps.setInt(1, s.getId());
                    ps.executeUpdate();
                }
                insertMarks(con, s);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;   // kitni rows delete hui
        }
    }

    // Helper: batch se saare subjects ek saath insert
    private void insertMarks(Connection con, Student s) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO marks (student_id, subject, marks) VALUES (?, ?, ?)")) {
            for (Map.Entry<String, Double> e : s.getMarks().entrySet()) {
                ps.setInt(1, s.getId());
                ps.setString(2, e.getKey());
                ps.setDouble(3, e.getValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // Helper: ek student ke marks load karo
    private void loadMarks(Connection con, Student s) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT subject, marks FROM marks WHERE student_id = ? ORDER BY subject")) {
            ps.setInt(1, s.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    s.addMarks(rs.getString("subject"), rs.getDouble("marks"));
                }
            }
        }
    }
}
