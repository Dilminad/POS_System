package com.pos.ui.desktop;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;

public class RolesController {

    @FXML
    private ListView<String> rolesListView;
    @FXML
    private TableView<String[]> permissionsTable;
    @FXML
    private TableColumn<String[], String> moduleCol;
    @FXML
    private TableColumn<String[], String> readCol;
    @FXML
    private TableColumn<String[], String> writeCol;
    @FXML
    private TableColumn<String[], String> deleteCol;

    @FXML
    public void initialize() {
        if (rolesListView != null) {
            rolesListView.setItems(FXCollections.observableArrayList(
                    "ADMIN (System Architect)",
                    "MANAGER (Store Operations)",
                    "CASHIER (Standard POS)"));
            rolesListView.getSelectionModel().selectFirst();
        }

        moduleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
        readCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
        writeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));
        deleteCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[3]));

        permissionsTable.setItems(FXCollections.observableArrayList(
                new String[] { "POS Core Sales", "✅ Yes", "✅ Yes", "❌ No" },
                new String[] { "Inventory Management", "✅ Yes", "✅ Yes", "❌ No" },
                new String[] { "Promotions Hub", "✅ Yes", "❌ No", "❌ No" },
                new String[] { "Business Analytics", "✅ Yes", "❌ No", "❌ No" },
                new String[] { "Staff & Users", "✅ Yes", "❌ No", "❌ No" },
                new String[] { "System Configuration", "❌ No", "❌ No", "❌ No" }));
    }

    @FXML
    private void handleAddRole() {
        System.out.println("Add role dialog opened.");
    }

    @FXML
    private void handleSavePermissions() {
        System.out.println("Permissions saved.");
    }
}
