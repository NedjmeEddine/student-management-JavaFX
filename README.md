# School Management System

A simple desktop app built with JavaFX, FXML, CSS, and SQLite to manage students, teachers, and grades.

## Preview



https://github.com/user-attachments/assets/523870ca-4963-4b77-9e0f-30eaad991a64



## Features

- **Login Interface** — Authenticates users against the local SQLite database.
- **Student Registration Form** — Add, edit, delete, and search student records.
- **Teacher Management** — Add, edit, delete, and search teacher records.
- **Grade Management** — Assign numeric scores (`0–20`) to students and teachers by subject and term.
- **CRUD & TableView** — Full Create, Read, Update, Delete operations backed by `TableView` on every tab.

## Manual

1. Run the app with `./mvnw javafx:run` (or run `SchoolApp` in IntelliJ IDEA).
2. Sign in on the **Login** screen with `admin` / `admin123`.
3. Switch between the **Students**, **Teachers**, and **Grades** tabs.
4. Fill out the form on the left and click **Add** to create a record, or select any row in the `TableView` to **Update** or **Delete** it.
5. Use the search bar above each `TableView` to filter records, or click **Sign Out** to return to login.

On first launch, `school.db` is created automatically with sample data.

## Project Structure

```
demo/
├── pom.xml
├── school.db                            # Auto-created SQLite database (gitignored)
├── README.md
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/example/demo/
    │       ├── SchoolApp.java           # Entry point, scene switcher, alerts
    │       ├── Database.java            # SQLite schema, seed, login + CRUD
    │       ├── Models.java              # Student, Teacher, Grade records
    │       ├── LoginController.java     # Login screen
    │       └── DashboardController.java # Students, Teachers, Grades tabs
    └── resources/com/example/demo/
        ├── login.fxml
        ├── dashboard.fxml
        └── styles.css
```

## Requirements

- Java 21+
- Maven (or `./mvnw`)
