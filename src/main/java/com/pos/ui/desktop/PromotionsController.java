package com.pos.ui.desktop;

import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;

public class PromotionsController {

    @FXML
    private TableView<String[]> promotionsTable;
    @FXML
    private TableColumn<String[], String> codeCol;
    @FXML
    private TableColumn<String[], String> discountCol;
    @FXML
    private TableColumn<String[], String> validUntilCol;
    @FXML
    private TableColumn<String[], String> statusCol;

    @FXML
    public void initialize() {
        codeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
        discountCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
        validUntilCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[3]));

        promotionsTable.setItems(FXCollections.observableArrayList(
                new String[] { "SUMMER26", "15.00%", "2026-08-31", "Active" },
                new String[] { "WELCOME10", "10.00%", "No Expiry", "Active" },
                new String[] { "BLACKFRIDAY", "50.00%", "2025-11-28", "Expired" }));
    }

    @FXML
    private void handleCreatePromotion() {
        System.out.println("Create dialog opened.");
    }

    @FXML
    private void handleDeactivate() {
        System.out.println("Promotion deactivated.");
    }
}
