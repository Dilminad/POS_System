package com.pos.ui.desktop;

import com.pos.core.domain.Role;
import com.pos.core.domain.User;
import com.pos.core.usecase.UserManagementUseCase;
import com.pos.data.MysqlUserRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class UserManagementController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private ComboBox<Role> roleComboBox;
    @FXML
    private Label statusLabel;

    @FXML
    private TableView<User> usersTable;
    @FXML
    private TableColumn<User, Integer> idCol;
    @FXML
    private TableColumn<User, String> usernameCol;
    @FXML
    private TableColumn<User, Role> roleCol;
    @FXML
    private TableColumn<User, Boolean> activeCol;

    private UserManagementUseCase userManagementUseCase;
    private ObservableList<User> userList;

    @FXML
    public void initialize() {
        userManagementUseCase = new UserManagementUseCase(new MysqlUserRepository());

        roleComboBox.getItems().setAll(Role.values());
        roleComboBox.getSelectionModel().selectFirst();

        loadUsers();
    }

    private void loadUsers() {
        userList = FXCollections.observableArrayList(userManagementUseCase.getAllUsers());
        usersTable.setItems(userList);
    }

    @FXML
    private void handleAddUser() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        Role role = roleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Username and Password cannot be empty.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            User newUser = userManagementUseCase.createUser(username, password, role);
            userList.add(newUser);
            statusLabel.setText("User added successfully!");
            statusLabel.setStyle("-fx-text-fill: green;");
            usernameField.clear();
            passwordField.clear();
        } catch (Exception e) {
            statusLabel.setText(e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void handleDelete() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a user to delete.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (selected.getUsername().equals("admin")) {
            statusLabel.setText("Cannot delete the default admin account.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        userManagementUseCase.deleteUser(selected.getId());
        userList.remove(selected);
        statusLabel.setText("User deleted (deactivated).");
        statusLabel.setStyle("-fx-text-fill: green;");
    }
}
