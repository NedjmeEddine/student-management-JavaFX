package com.example.demo;

import com.example.demo.Models.Grade;
import com.example.demo.Models.Student;
import com.example.demo.Models.Teacher;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Database {
    private static final String URL = "jdbc:sqlite:school.db";

    private Database() {}

    private static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void init() throws SQLException {
        try (Connection conn = connect(); Statement st = conn.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL,
                        full_name TEXT NOT NULL
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS students (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        student_code TEXT NOT NULL UNIQUE,
                        full_name TEXT NOT NULL,
                        class_name TEXT NOT NULL,
                        email TEXT,
                        phone TEXT,
                        enrollment_date TEXT NOT NULL
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS teachers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        teacher_code TEXT NOT NULL UNIQUE,
                        full_name TEXT NOT NULL,
                        subject TEXT NOT NULL,
                        department TEXT NOT NULL,
                        email TEXT,
                        phone TEXT
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS grades (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        student_id INTEGER NOT NULL REFERENCES students(id) ON DELETE CASCADE,
                        teacher_id INTEGER REFERENCES teachers(id) ON DELETE SET NULL,
                        subject TEXT NOT NULL,
                        score REAL NOT NULL CHECK(score >= 0 AND score <= 20),
                        term TEXT NOT NULL
                    )""");

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next() && rs.getInt(1) > 0) return;
            }
            seed(conn);
        }
    }

    private static void seed(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users(username, password_hash, full_name) VALUES (?, ?, ?)")) {
            ps.setString(1, "admin");
            ps.setString(2, sha256("admin123"));
            ps.setString(3, "School Administrator");
            ps.executeUpdate();
        }
        try (Statement st = conn.createStatement()) {
            st.execute("""
                    INSERT INTO students(student_code, full_name, class_name, email, phone, enrollment_date) VALUES
                    ('STU-001', 'Amina Benali', 'Grade 10-A', 'amina@school.edu', '555-0101', '2026-09-01'),
                    ('STU-002', 'Lucas Martin', 'Grade 10-A', 'lucas@school.edu', '555-0102', '2026-09-01'),
                    ('STU-003', 'Sofia Haddad', 'Grade 11-B', 'sofia@school.edu', '555-0103', '2026-09-02')""");
            st.execute("""
                    INSERT INTO teachers(teacher_code, full_name, subject, department, email, phone) VALUES
                    ('TCH-001', 'Dr. Karim Mansour', 'Mathematics', 'Science & Math', 'karim@school.edu', '555-0201'),
                    ('TCH-002', 'Claire Dubois', 'Literature', 'Humanities', 'claire@school.edu', '555-0202')""");
            st.execute("""
                    INSERT INTO grades(student_id, teacher_id, subject, score, term) VALUES
                    (1, 1, 'Mathematics', 17.5, 'Fall 2026'),
                    (2, 1, 'Mathematics', 14.5, 'Fall 2026'),
                    (3, 2, 'Literature', 16.5, 'Fall 2026')""");
        }
    }

    // ---- Auth ----

    public static Optional<String> login(String username, String password) throws SQLException {
        String sql = "SELECT full_name FROM users WHERE username = ? AND password_hash = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getString(1)) : Optional.empty();
            }
        }
    }

    // ---- Students ----

    public static List<Student> getStudents(String query) throws SQLException {
        String pattern = like(query);
        String sql = """
                SELECT id, student_code, full_name, class_name, email, phone, enrollment_date
                FROM students
                WHERE LOWER(student_code) LIKE ? OR LOWER(full_name) LIKE ?
                   OR LOWER(class_name) LIKE ? OR LOWER(COALESCE(email, '')) LIKE ?
                ORDER BY id DESC""";
        List<Student> list = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                            rs.getInt("id"), rs.getString("student_code"), rs.getString("full_name"),
                            rs.getString("class_name"), rs.getString("email"),
                            rs.getString("phone"), rs.getString("enrollment_date")));
                }
            }
        }
        return list;
    }

    public static void saveStudent(Student s) throws SQLException {
        boolean isUpdate = s.id() > 0;
        String sql = isUpdate
                ? "UPDATE students SET student_code=?, full_name=?, class_name=?, email=?, phone=?, enrollment_date=? WHERE id=?"
                : "INSERT INTO students(student_code, full_name, class_name, email, phone, enrollment_date) VALUES (?,?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.code());
            ps.setString(2, s.fullName());
            ps.setString(3, s.className());
            ps.setString(4, s.email());
            ps.setString(5, s.phone());
            ps.setString(6, s.enrollmentDate());
            if (isUpdate) ps.setInt(7, s.id());
            ps.executeUpdate();
        }
    }

    public static void deleteStudent(int id) throws SQLException {
        deleteById("students", id);
    }

    // ---- Teachers ----

    public static List<Teacher> getTeachers(String query) throws SQLException {
        String pattern = like(query);
        String sql = """
                SELECT id, teacher_code, full_name, subject, department, email, phone
                FROM teachers
                WHERE LOWER(teacher_code) LIKE ? OR LOWER(full_name) LIKE ?
                   OR LOWER(subject) LIKE ? OR LOWER(department) LIKE ?
                ORDER BY id DESC""";
        List<Teacher> list = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Teacher(
                            rs.getInt("id"), rs.getString("teacher_code"), rs.getString("full_name"),
                            rs.getString("subject"), rs.getString("department"),
                            rs.getString("email"), rs.getString("phone")));
                }
            }
        }
        return list;
    }

    public static void saveTeacher(Teacher t) throws SQLException {
        boolean isUpdate = t.id() > 0;
        String sql = isUpdate
                ? "UPDATE teachers SET teacher_code=?, full_name=?, subject=?, department=?, email=?, phone=? WHERE id=?"
                : "INSERT INTO teachers(teacher_code, full_name, subject, department, email, phone) VALUES (?,?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.code());
            ps.setString(2, t.fullName());
            ps.setString(3, t.subject());
            ps.setString(4, t.department());
            ps.setString(5, t.email());
            ps.setString(6, t.phone());
            if (isUpdate) ps.setInt(7, t.id());
            ps.executeUpdate();
        }
    }

    public static void deleteTeacher(int id) throws SQLException {
        deleteById("teachers", id);
    }

    // ---- Grades ----

    public static List<Grade> getGrades(String query) throws SQLException {
        String pattern = like(query);
        String sql = """
                SELECT g.id, g.student_id, s.student_code || ' - ' || s.full_name AS student_name,
                       g.teacher_id, COALESCE(t.full_name, 'Unassigned') AS teacher_name,
                       g.subject, g.score, g.term
                FROM grades g
                JOIN students s ON s.id = g.student_id
                LEFT JOIN teachers t ON t.id = g.teacher_id
                WHERE LOWER(s.full_name) LIKE ? OR LOWER(s.student_code) LIKE ?
                   OR LOWER(COALESCE(t.full_name, '')) LIKE ? OR LOWER(g.subject) LIKE ?
                   OR LOWER(g.term) LIKE ?
                ORDER BY g.id DESC""";
        List<Grade> list = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) ps.setString(i, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int rawTeacher = rs.getInt("teacher_id");
                    Integer teacherId = rs.wasNull() ? null : rawTeacher;
                    list.add(new Grade(
                            rs.getInt("id"), rs.getInt("student_id"), rs.getString("student_name"),
                            teacherId, rs.getString("teacher_name"), rs.getString("subject"),
                            rs.getDouble("score"), rs.getString("term")));
                }
            }
        }
        return list;
    }

    public static void saveGrade(Grade g) throws SQLException {
        boolean isUpdate = g.id() > 0;
        String sql = isUpdate
                ? "UPDATE grades SET student_id=?, teacher_id=?, subject=?, score=?, term=? WHERE id=?"
                : "INSERT INTO grades(student_id, teacher_id, subject, score, term) VALUES (?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, g.studentId());
            if (g.teacherId() != null) ps.setInt(2, g.teacherId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, g.subject());
            ps.setDouble(4, g.score());
            ps.setString(5, g.term());
            if (isUpdate) ps.setInt(6, g.id());
            ps.executeUpdate();
        }
    }

    public static void deleteGrade(int id) throws SQLException {
        deleteById("grades", id);
    }

    // ---- Helpers ----

    private static void deleteById(String table, int id) throws SQLException {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM " + table + " WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static String like(String q) {
        return "%" + (q == null ? "" : q.trim().toLowerCase()) + "%";
    }

    // shortcut: unsalted SHA-256 for single-user local desktop DB; switch to Argon2/bcrypt for multi-user or networked apps
    private static String sha256(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
