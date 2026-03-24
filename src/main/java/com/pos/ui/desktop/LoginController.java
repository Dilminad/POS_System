package com.pos.ui.desktop;

import com.pos.core.domain.User;
import com.pos.core.domain.UserSession;
import com.pos.core.repository.UserRepository;
import com.pos.core.usecase.AuthenticationUseCase;
import com.pos.data.MysqlUserRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private AuthenticationUseCase authUseCase;

    @FXML
    public void initialize() {
        UserRepository userRepository = new MysqlUserRepository();
        authUseCase = new AuthenticationUseCase(userRepository);
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        try {
            User user = authUseCase.login(username, password);
            UserSession.getInstance().setCurrentUser(user);
            loadDashboard();
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }

    private void loadDashboard() {
        try {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/pos/ui/desktop/dashboard.fxml"));
            stage.setTitle("POS Dashboard - " + UserSession.getInstance().getCurrentUser().getRole());
            stage.setScene(new Scene(root, 900, 700));
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Failed to load dashboard.");
        }
    }
}
