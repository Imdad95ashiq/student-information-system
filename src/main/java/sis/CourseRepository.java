package sis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Courses, enrollments and grades. */
public class CourseRepository {

    private final Database db;

    public CourseRepository(Database db) {
        this.db = db;
    }

    public void add(String code, String title, int credits) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO courses (code, title, credits) VALUES (?, ?, ?)")) {
            ps.setString(1, code);
            ps.setString(2, title);
            ps.setInt(3, credits);
            ps.executeUpdate();
        }
    }

    public List<Course> findAll() throws SQLException {
        List<Course> result = new ArrayList<>();
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM courses ORDER BY code");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Course(rs.getInt("id"), rs.getString("code"),
                        rs.getString("title"), rs.getInt("credits")));
            }
        }
        return result;
    }

    public void enroll(int studentId, int courseId) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)")) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }

    public boolean setGrade(int studentId, int courseId, double grade) throws SQLException {
        try (Connection c = db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE enrollments SET grade = ? WHERE student_id = ? AND course_id = ?")) {
            ps.setDouble(1, grade);
            ps.setInt(2, studentId);
            ps.setInt(3, courseId);
            return ps.executeUpdate() == 1;
        }
    }

    /** One student's courses with grades (JOIN over all three tables). */
    public List<String> transcript(int studentId) throws SQLException {
        String sql = "SELECT c.code, c.title, c.credits, e.grade "
                + "FROM enrollments e "
                + "JOIN courses c ON c.id = e.course_id "
                + "WHERE e.student_id = ? "
                + "ORDER BY c.code";
        List<String> lines = new ArrayList<>();
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double grade = rs.getDouble("grade");
                    String gradeText = rs.wasNull() ? "open" : String.format("%.1f", grade);
                    lines.add(String.format("%-8s %-35s %2d CP  %s", rs.getString("code"),
                            rs.getString("title"), rs.getInt("credits"), gradeText));
                }
            }
        }
        return lines;
    }

    /** Average grade weighted by credit points; only graded courses count. */
    public Double weightedAverage(int studentId) throws SQLException {
        String sql = "SELECT SUM(e.grade * c.credits) / SUM(c.credits) AS avg "
                + "FROM enrollments e JOIN courses c ON c.id = e.course_id "
                + "WHERE e.student_id = ? AND e.grade IS NOT NULL";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double avg = rs.getDouble("avg");
                    return rs.wasNull() ? null : avg;
                }
                return null;
            }
        }
    }
}
