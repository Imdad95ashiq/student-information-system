package sis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the students table. PreparedStatements keep user input out of the SQL text. */
public class StudentRepository {

    private final Database db;

    public StudentRepository(Database db) {
        this.db = db;
    }

    public int add(String matricNo, String firstName, String lastName, String email) throws SQLException {
        String sql = "INSERT INTO students (matric_no, first_name, last_name, email) VALUES (?, ?, ?, ?)";
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, matricNo);
            ps.setString(2, firstName);
            ps.setString(3, lastName);
            ps.setString(4, email);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public List<Student> findAll() throws SQLException {
        return query("SELECT * FROM students ORDER BY last_name, first_name", null);
    }

    /** Searches name, matriculation number and email. */
    public List<Student> search(String text) throws SQLException {
        String sql = "SELECT * FROM students "
                + "WHERE first_name LIKE ? OR last_name LIKE ? OR matric_no LIKE ? OR email LIKE ? "
                + "ORDER BY last_name, first_name";
        return query(sql, "%" + text + "%");
    }

    public boolean updateEmail(int id, String email) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE students SET email = ? WHERE id = ?")) {
            ps.setString(1, email);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Student> query(String sql, String likeValue) throws SQLException {
        List<Student> result = new ArrayList<>();
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (likeValue != null) {
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, likeValue);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Student(
                            rs.getInt("id"),
                            rs.getString("matric_no"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("email")));
                }
            }
        }
        return result;
    }
}
