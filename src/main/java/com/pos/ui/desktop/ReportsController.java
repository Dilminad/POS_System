package com.pos.ui.desktop;

import com.pos.core.domain.Order;
import com.pos.core.repository.OrderRepository;
import com.pos.data.MysqlOrderRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.cell.PropertyValueFactory;

public class ReportsController {

    @FXML
    private ListView<String> reportMenu;
    @FXML
    private Label reportTitleLabel;
    @FXML
    private Label summaryLabel1;
    @FXML
    private Label summaryLabel2;
    @FXML
    private StackPane reportContentArea;

    private OrderRepository orderRepository;

    @FXML
    public void initialize() {
        orderRepository = new MysqlOrderRepository();

        reportMenu.getItems().addAll(
                "Sales Report",
                "Purchase Report",
                "Inventory Report",
                "Supplier Report",
                "Customer Report",
                "Product Report",
                "Income Report",
                "Tax Report",
                "Profit & Loss",
                "Annual Report");

        reportMenu.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadReport(newVal);
            }
        });

        reportMenu.getSelectionModel().selectFirst();
    }

    private void loadReport(String reportType) {
        reportTitleLabel.setText(reportType);
        reportContentArea.getChildren().clear();

        // Dynamic Report Loading Logic
        switch (reportType) {
            case "Sales Report":
                loadSalesReport();
                break;
            case "Income Report": // Let's combine this with Sales for now
            case "Profit & Loss":
            case "Annual Report":
                loadSalesReport();
                summaryLabel2.setText("(Data derived from Sales)");
                break;
            case "Inventory Report":
            case "Product Report":
                showPlaceholder("Please use the 'Inventory' tab on the Dashboard to view products and stock.");
                summaryLabel1.setText("Total Products: N/A");
                summaryLabel2.setText("");
                break;
            case "Purchase Report":
            case "Supplier Report":
            case "Customer Report":
            case "Tax Report":
                showPlaceholder("DATABASE UPDATE REQUIRED\nTo view '" + reportType
                        + "', an Admin must authorize creating new MySQL Tables for this module.");
                summaryLabel1.setText("Pending Database Setup");
                summaryLabel2.setText("");
                break;
        }
    }

    private void loadSalesReport() {
        List<Order> orders = orderRepository.findAll();

        TableView<Order> ordersTable = new TableView<>();

        TableColumn<Order, Integer> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Order, String> dateCol = new TableColumn<>("Date & Time");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        dateCol.setCellValueFactory(cellData -> {
            Date date = cellData.getValue().getOrderDate();
            return new SimpleStringProperty(date != null ? sdf.format(date) : "N/A");
        });
        dateCol.setPrefWidth(200);

        TableColumn<Order, String> totalCol = new TableColumn<>("Total Amount");
        totalCol.setCellValueFactory(
                cellData -> new SimpleStringProperty(String.format("$%.2f", cellData.getValue().getTotalAmount())));
        totalCol.setPrefWidth(150);

        ordersTable.getColumns().addAll(idCol, dateCol, totalCol);
        ordersTable.setItems(FXCollections.observableArrayList(orders));

        // Analytics calculations
        double totalRev = orders.stream().mapToDouble(Order::getTotalAmount).sum();
        summaryLabel1.setText(String.format("Total Revenue: $%.2f", totalRev));
        summaryLabel2.setText("Total Transactions: " + orders.size());

        reportContentArea.getChildren().add(ordersTable);
    }

    private void showPlaceholder(String message) {
        Label lbl = new Label(message);
        lbl.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d; -fx-alignment: center; -fx-text-alignment: center;");
        lbl.setWrapText(true);
        reportContentArea.getChildren().add(lbl);
    }

    @FXML
    private void handleRefresh() {
        String selected = reportMenu.getSelectionModel().getSelectedItem();
        if (selected != null) {
            loadReport(selected);
        }
    }
}
