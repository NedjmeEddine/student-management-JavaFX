package com.example.demo;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleLogin() {
        String user = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String pass = passwordField.getText() == null ? "" : passwordField.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            showError("Enter both username and password.");
            return;
        }
        try {
            Optional<String> fullName = Database.login(user, pass);
            if (fullName.isPresent()) {
                SchoolApp.showDashboard(fullName.get());
            } else {
                showError("Invalid username or password.");
                passwordField.clear();
                passwordField.requestFocus();
            }
        } catch (SQLException | IOException e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
