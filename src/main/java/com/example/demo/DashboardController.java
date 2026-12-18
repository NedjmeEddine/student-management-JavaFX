package com.example.demo;

import com.example.demo.Models.Grade;
import com.example.demo.Models.Student;
import com.example.demo.Models.Teacher;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class DashboardController {

    @FXML private Label userLabel;

    // ---- Students Tab ----
    @FXML private TextField sCode, sName, sClass, sEmail, sPhone, sSearch;
    @FXML private DatePicker sDate;
    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, String> sColCode, sColName, sColClass, sColEmail, sColPhone, sColDate;

    // ---- Teachers Tab ----
    @FXML private TextField tCode, tName, tSubject, tDepartment, tEmail, tPhone, tSearch;
    @FXML private TableView<Teacher> teacherTable;
    @FXML private TableColumn<Teacher, String> tColCode, tColName, tColSubject, tColDept, tColEmail, tColPhone;

    // ---- Grades Tab ----
    @FXML private ComboBox<Student> gStudent;
    @FXML private ComboBox<Teacher> gTeacher;
    @FXML private ComboBox<String> gTerm;
    @FXML private TextField gSubject, gScore, gSearch;
    @FXML private TableView<Grade> gradeTable;
    @FXML private TableColumn<Grade, String> gColStudent, gColTeacher, gColSubject, gColScore, gColTerm;

    private Student selectedStudent;
    private Teacher selectedTeacher;
    private Grade selectedGrade;

    public void setUser(String fullName) {
        userLabel.setText(fullName);
    }

    @FXML
    public void initialize() {
        setupStudentsTab();
        setupTeachersTab();
        setupGradesTab();
        refreshAll();
    }

    @FXML
    private void handleLogout() {
        if (!SchoolApp.confirm("Sign Out", "Are you sure you want to sign out?")) return;
        try {
            SchoolApp.showLogin();
        } catch (IOException e) {
            SchoolApp.error("Navigation Error", e.getMessage());
        }
    }

    // ==================== STUDENTS ====================

    private void setupStudentsTab() {
        bind(sColCode, Student::code);
        bind(sColName, Student::fullName);
        bind(sColClass, Student::className);
        bind(sColEmail, Student::email);
        bind(sColPhone, Student::phone);
        bind(sColDate, Student::enrollmentDate);

        studentTable.setPlaceholder(new Label("No students found."));
        sDate.setValue(LocalDate.now());
        sSearch.textProperty().addListener((o, a, q) -> loadStudents(q));
        studentTable.getSelectionModel().selectedItemProperty().addListener((o, a, s) -> {
            if (s == null) return;
            selectedStudent = s;
            sCode.setText(s.code());
            sName.setText(s.fullName());
            sClass.setText(s.className());
            sEmail.setText(s.email());
            sPhone.setText(s.phone());
            try { sDate.setValue(LocalDate.parse(s.enrollmentDate())); }
            catch (DateTimeParseException | NullPointerException e) { sDate.setValue(LocalDate.now()); }
        });
    }

    @FXML private void addStudent() { saveStudent(0); }

    @FXML
    private void updateStudent() {
        if (selectedStudent == null) { SchoolApp.error("No Selection", "Select a student to update."); return; }
        saveStudent(selectedStudent.id());
    }

    private void saveStudent(int id) {
        String code = trim(sCode), name = trim(sName), cls = trim(sClass);
        LocalDate date = sDate.getValue();
        if (code.isEmpty() || name.isEmpty() || cls.isEmpty() || date == null) {
            SchoolApp.error("Validation", "Code, Full Name, Class, and Enrollment Date are required.");
            return;
        }
        try {
            Database.saveStudent(new Student(id, code, name, cls, trim(sEmail), trim(sPhone), date.toString()));
            clearStudent();
            refreshAll();
        } catch (SQLException e) {
            SchoolApp.error("Save Failed", friendlySql(e, "Student code already exists."));
        }
    }

    @FXML
    private void deleteStudent() {
        if (selectedStudent == null) { SchoolApp.error("No Selection", "Select a student to delete."); return; }
        if (!SchoolApp.confirm("Delete Student", "Delete " + selectedStudent.fullName() + " and their grades?")) return;
        try {
            Database.deleteStudent(selectedStudent.id());
            clearStudent();
            refreshAll();
        } catch (SQLException e) {
            SchoolApp.error("Delete Failed", e.getMessage());
        }
    }

    @FXML
    private void clearStudent() {
        selectedStudent = null;
        sCode.clear(); sName.clear(); sClass.clear(); sEmail.clear(); sPhone.clear();
        sDate.setValue(LocalDate.now());
        studentTable.getSelectionModel().clearSelection();
    }

    private void loadStudents(String q) {
        try {
            List<Student> list = Database.getStudents(q);
            studentTable.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            SchoolApp.error("Load Error", e.getMessage());
        }
    }

    // ==================== TEACHERS ====================

    private void setupTeachersTab() {
        bind(tColCode, Teacher::code);
        bind(tColName, Teacher::fullName);
        bind(tColSubject, Teacher::subject);
        bind(tColDept, Teacher::department);
        bind(tColEmail, Teacher::email);
        bind(tColPhone, Teacher::phone);

        teacherTable.setPlaceholder(new Label("No teachers found."));
        tSearch.textProperty().addListener((o, a, q) -> loadTeachers(q));
        teacherTable.getSelectionModel().selectedItemProperty().addListener((o, a, t) -> {
            if (t == null) return;
            selectedTeacher = t;
            tCode.setText(t.code());
            tName.setText(t.fullName());
            tSubject.setText(t.subject());
            tDepartment.setText(t.department());
            tEmail.setText(t.email());
            tPhone.setText(t.phone());
        });
    }

    @FXML private void addTeacher() { saveTeacher(0); }

    @FXML
    private void updateTeacher() {
        if (selectedTeacher == null) { SchoolApp.error("No Selection", "Select a teacher to update."); return; }
        saveTeacher(selectedTeacher.id());
    }

    private void saveTeacher(int id) {
        String code = trim(tCode), name = trim(tName), subj = trim(tSubject), dept = trim(tDepartment);
        if (code.isEmpty() || name.isEmpty() || subj.isEmpty() || dept.isEmpty()) {
            SchoolApp.error("Validation", "Code, Full Name, Subject, and Department are required.");
            return;
        }
        try {
            Database.saveTeacher(new Teacher(id, code, name, subj, dept, trim(tEmail), trim(tPhone)));
            clearTeacher();
            refreshAll();
        } catch (SQLException e) {
            SchoolApp.error("Save Failed", friendlySql(e, "Teacher code already exists."));
        }
    }

    @FXML
    private void deleteTeacher() {
        if (selectedTeacher == null) { SchoolApp.error("No Selection", "Select a teacher to delete."); return; }
        if (!SchoolApp.confirm("Delete Teacher", "Delete " + selectedTeacher.fullName() + "?")) return;
        try {
            Database.deleteTeacher(selectedTeacher.id());
            clearTeacher();
            refreshAll();
        } catch (SQLException e) {
            SchoolApp.error("Delete Failed", e.getMessage());
        }
    }

    @FXML
    private void clearTeacher() {
        selectedTeacher = null;
        tCode.clear(); tName.clear(); tSubject.clear(); tDepartment.clear(); tEmail.clear(); tPhone.clear();
        teacherTable.getSelectionModel().clearSelection();
    }

    private void loadTeachers(String q) {
        try {
            List<Teacher> list = Database.getTeachers(q);
            teacherTable.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            SchoolApp.error("Load Error", e.getMessage());
        }
    }

    // ==================== GRADES ====================

    private void setupGradesTab() {
        bind(gColStudent, Grade::studentName);
        bind(gColTeacher, Grade::teacherName);
        bind(gColSubject, Grade::subject);
        bind(gColScore, g -> String.format(Locale.US, "%.1f", g.score()));
        bind(gColTerm, Grade::term);

        gradeTable.setPlaceholder(new Label("No grades recorded."));
        gTerm.setItems(FXCollections.observableArrayList("Fall 2026", "Spring 2027", "Summer 2027"));
        gTerm.getEditor().setText("Fall 2026");

        gTeacher.valueProperty().addListener((o, a, t) -> {
            if (t != null && trim(gSubject).isEmpty()) gSubject.setText(t.subject());
        });
        gSearch.textProperty().addListener((o, a, q) -> loadGrades(q));

        gradeTable.getSelectionModel().selectedItemProperty().addListener((o, a, g) -> {
            if (g == null) return;
            selectedGrade = g;
            gStudent.getItems().stream().filter(s -> s.id() == g.studentId()).findFirst()
                    .ifPresent(s -> gStudent.getSelectionModel().select(s));
            if (g.teacherId() == null) gTeacher.getSelectionModel().clearSelection();
            else gTeacher.getItems().stream().filter(t -> t.id() == g.teacherId()).findFirst()
                    .ifPresent(t -> gTeacher.getSelectionModel().select(t));
            gSubject.setText(g.subject());
            gScore.setText(String.format(Locale.US, "%.1f", g.score()));
            gTerm.getEditor().setText(g.term());
        });
    }

    @FXML private void addGrade() { saveGrade(0); }

    @FXML
    private void updateGrade() {
        if (selectedGrade == null) { SchoolApp.error("No Selection", "Select a grade to update."); return; }
        saveGrade(selectedGrade.id());
    }

    private void saveGrade(int id) {
        Student student = gStudent.getValue();
        Teacher teacher = gTeacher.getValue();
        String subj = trim(gSubject), scoreText = trim(gScore), term = gTerm.getEditor().getText().trim();
        if (student == null || subj.isEmpty() || scoreText.isEmpty() || term.isEmpty()) {
            SchoolApp.error("Validation", "Student, Subject, Score, and Term are required.");
            return;
        }
        double score;
        try {
            score = Double.parseDouble(scoreText);
        } catch (NumberFormatException e) {
            SchoolApp.error("Invalid Score", "Score must be a number between 0 and 20.");
            return;
        }
        if (score < 0 || score > 20) {
            SchoolApp.error("Invalid Score", "Score must be between 0 and 20.");
            return;
        }
        try {
            Integer teacherId = teacher != null ? teacher.id() : null;
            Database.saveGrade(new Grade(id, student.id(), null, teacherId, null, subj, score, term));
            clearGrade();
            loadGrades(gSearch.getText());
        } catch (SQLException e) {
            SchoolApp.error("Save Failed", e.getMessage());
        }
    }

    @FXML
    private void deleteGrade() {
        if (selectedGrade == null) { SchoolApp.error("No Selection", "Select a grade to delete."); return; }
        if (!SchoolApp.confirm("Delete Grade", "Delete " + selectedGrade.subject() + " grade for " + selectedGrade.studentName() + "?")) return;
        try {
            Database.deleteGrade(selectedGrade.id());
            clearGrade();
            loadGrades(gSearch.getText());
        } catch (SQLException e) {
            SchoolApp.error("Delete Failed", e.getMessage());
        }
    }

    @FXML
    private void clearGrade() {
        selectedGrade = null;
        gStudent.getSelectionModel().clearSelection();
        gTeacher.getSelectionModel().clearSelection();
        gSubject.clear();
        gScore.clear();
        gTerm.getEditor().setText("Fall 2026");
        gradeTable.getSelectionModel().clearSelection();
    }

    private void loadGrades(String q) {
        try {
            gradeTable.setItems(FXCollections.observableArrayList(Database.getGrades(q)));
        } catch (SQLException e) {
            SchoolApp.error("Load Error", e.getMessage());
        }
    }

    // ==================== SHARED HELPERS ====================

    private void refreshAll() {
        loadStudents(sSearch.getText());
        loadTeachers(tSearch.getText());
        try {
            gStudent.setItems(FXCollections.observableArrayList(Database.getStudents("")));
            gTeacher.setItems(FXCollections.observableArrayList(Database.getTeachers("")));
        } catch (SQLException e) {
            SchoolApp.error("Load Error", e.getMessage());
        }
        loadGrades(gSearch.getText());
    }

    private static <T> void bind(TableColumn<T, String> col, Function<T, String> getter) {
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
    }

    private static String trim(TextField f) {
        return f.getText() == null ? "" : f.getText().trim();
    }

    private static String friendlySql(SQLException e, String uniqueMsg) {
        return e.getMessage() != null && e.getMessage().contains("UNIQUE") ? uniqueMsg : e.getMessage();
    }
}
