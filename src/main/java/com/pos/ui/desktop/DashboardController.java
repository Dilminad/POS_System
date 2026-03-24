package com.pos.ui.desktop;

import com.pos.core.domain.Role;
import com.pos.core.domain.User;
import com.pos.core.domain.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.io.IOException;

public class DashboardController {

    @FXML
    private Button posButton;
    @FXML
    private Button inventoryButton;
    @FXML
    private Button usersButton;
    @FXML
    private Button reportsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button promotionsButton;
    @FXML
    private Button rolesButton;
    @FXML
    private StackPane contentArea;

    @FXML
    private Label storeNameLabel;
    @FXML
    private javafx.scene.control.TextField globalSearchField;
    @FXML
    private Label currentUserLabel;
    @FXML
    private Label currentUserRoleLabel;

    @FXML
    public void initialize() {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser != null) {
            if (currentUserLabel != null)
                currentUserLabel.setText(currentUser.getUsername());
            if (currentUserRoleLabel != null)
                currentUserRoleLabel.setText(currentUser.getRole().name());

            // Load Store Name dynamically
            java.util.Properties props = new java.util.Properties();
            try (java.io.InputStream in = new java.io.FileInputStream("store_config.properties")) {
                props.load(in);
                if (storeNameLabel != null) {
                    storeNameLabel.setText(props.getProperty("store_name", "My Enterprise POS"));
                }
            } catch (Exception e) {
                if (storeNameLabel != null) {
                    storeNameLabel.setText("My Enterprise POS");
                }
            }

            // Role-based access control
            if (currentUser.getRole() == Role.CASHIER) {
                inventoryButton.setVisible(false);
                inventoryButton.setManaged(false);
                usersButton.setVisible(false);
                usersButton.setManaged(false);
                reportsButton.setVisible(false);
                reportsButton.setManaged(false);
                settingsButton.setVisible(false);
                settingsButton.setManaged(false);
                promotionsButton.setVisible(false);
                promotionsButton.setManaged(false);
                rolesButton.setVisible(false);
                rolesButton.setManaged(false);
            }
        }
    }

    @FXML
    private void handleGlobalSearch() {
        System.out.println("Global search triggered for: " + globalSearchField.getText());
    }

    @FXML
    private void opentPOS() {
        loadView("/com/pos/ui/desktop/main.fxml");
    }

    @FXML
    private void openInventory() {
        loadView("/com/pos/ui/desktop/inventory.fxml");
    }

    @FXML
    private void openPromotions() {
        loadView("/com/pos/ui/desktop/promotions.fxml");
    }

    @FXML
    private void openUsers() {
        loadView("/com/pos/ui/desktop/user_management.fxml");
    }

    @FXML
    private void openRoles() {
        loadView("/com/pos/ui/desktop/roles.fxml");
    }

    @FXML
    private void openReports() {
        loadView("/com/pos/ui/desktop/reports.fxml");
    }

    @FXML
    private void openSettings() {
        loadView("/com/pos/ui/desktop/settings.fxml");
    }

    @FXML
    private void handleLogout() {
        UserSession.getInstance().logout();
        try {
            Stage stage = (Stage) contentArea.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/pos/ui/desktop/login.fxml"));
            stage.setTitle("POS Login");
            stage.setScene(new Scene(root, 600, 400));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadView(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
