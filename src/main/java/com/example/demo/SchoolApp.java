package com.example.demo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public class SchoolApp extends Application {
    private static Stage stage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        stage = primaryStage;
        try {
            Database.init();
        } catch (SQLException e) {
            error("Database Error", e.getMessage());
            return;
        }
        stage.setTitle("School Management System");
        showLogin();
        stage.show();
    }

    public static void showLogin() throws IOException {
        setScene("login.fxml", 440, 480, false);
    }

    public static void showDashboard(String userName) throws IOException {
        FXMLLoader loader = setScene("dashboard.fxml", 1120, 700, true);
        DashboardController ctrl = loader.getController();
        ctrl.setUser(userName);
    }

    private static FXMLLoader setScene(String fxml, int w, int h, boolean resizable) throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(SchoolApp.class.getResource(fxml)));
        Scene scene = new Scene(loader.load(), w, h);
        scene.getStylesheets().add(Objects.requireNonNull(SchoolApp.class.getResource("styles.css")).toExternalForm());
        stage.setResizable(resizable);
        stage.setScene(scene);
        stage.centerOnScreen();
        return loader;
    }

    public static void error(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean confirm(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.OK, ButtonType.CANCEL);
        a.setTitle(title);
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
