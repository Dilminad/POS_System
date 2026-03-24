package com.pos.ui.desktop;

import com.pos.core.domain.Promotion;
import com.pos.data.MysqlPromotionRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PromotionsController {

    @FXML
    private TableView<Promotion> promotionsTable;
    @FXML
    private TableColumn<Promotion, String> codeCol;
    @FXML
    private TableColumn<Promotion, String> discountCol;
    @FXML
    private TableColumn<Promotion, String> validUntilCol;
    @FXML
    private TableColumn<Promotion, String> statusCol;

    private MysqlPromotionRepository repository;
    private ObservableList<Promotion> promotionsList;

    @FXML
    public void initialize() {
        repository = new MysqlPromotionRepository();

        codeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));
        discountCol.setCellValueFactory(
                data -> new SimpleStringProperty(data.getValue().getDiscountPercentage().toString() + "%"));
        validUntilCol.setCellValueFactory(data -> {
            LocalDate date = data.getValue().getValidUntil();
            return new SimpleStringProperty(date != null ? date.toString() : "No Expiry");
        });
        statusCol.setCellValueFactory(data -> {
            boolean active = data.getValue().isActive();
            if (data.getValue().getValidUntil() != null && data.getValue().getValidUntil().isBefore(LocalDate.now())) {
                return new SimpleStringProperty("Expired");
            }
            return new SimpleStringProperty(active ? "Active" : "Inactive");
        });

        loadPromotions();
    }

    private void loadPromotions() {
        List<Promotion> promotions = repository.findAll();
        promotionsList = FXCollections.observableArrayList(promotions);
        promotionsTable.setItems(promotionsList);
    }

    @FXML
    private void handleCreatePromotion() {
        Dialog<Promotion> dialog = new Dialog<>();
        dialog.setTitle("Create Promotion");
        dialog.setHeaderText("Add a new discount code");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField codeField = new TextField();
        codeField.setPromptText("SUMMER26");
        TextField discountField = new TextField();
        discountField.setPromptText("15.00");
        DatePicker datePicker = new DatePicker();

        grid.add(new Label("Promo Code:"), 0, 0);
        grid.add(codeField, 1, 0);
        grid.add(new Label("Discount %:"), 0, 1);
        grid.add(discountField, 1, 1);
        grid.add(new Label("Valid Until:"), 0, 2);
        grid.add(datePicker, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    BigDecimal discount = new BigDecimal(discountField.getText());
                    return new Promotion(codeField.getText(), discount, datePicker.getValue(), true);
                } catch (Exception e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid discount percentage");
                    alert.showAndWait();
                    return null;
                }
            }
            return null;
        });

        Optional<Promotion> result = dialog.showAndWait();
        result.ifPresent(promo -> {
            repository.save(promo);
            loadPromotions();
        });
    }

    @FXML
    private void handleDeactivate() {
        Promotion selected = promotionsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            repository.deactivate(selected.getId());
            loadPromotions();
        } else {
            new Alert(Alert.AlertType.WARNING, "Please select a promotion to deactivate.").showAndWait();
        }
    }
}
