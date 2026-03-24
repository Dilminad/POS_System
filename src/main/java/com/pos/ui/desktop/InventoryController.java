package com.pos.ui.desktop;

import com.pos.core.domain.Product;
import com.pos.core.repository.ProductRepository;
import com.pos.data.MysqlProductRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class InventoryController {

    @FXML
    private TextField barcodeField;
    @FXML
    private TextField nameField;
    @FXML
    private TextField priceField;
    @FXML
    private TextField stockField;
    @FXML
    private Label statusLabel;

    @FXML
    private TableView<Product> productTable;
    @FXML
    private TableColumn<Product, Integer> idCol;
    @FXML
    private TableColumn<Product, String> barcodeCol;
    @FXML
    private TableColumn<Product, String> nameCol;
    @FXML
    private TableColumn<Product, Double> priceCol;
    @FXML
    private TableColumn<Product, Integer> stockCol;
    @FXML
    private TableColumn<Product, java.sql.Date> expiryCol;

    private ProductRepository productRepository;
    private ObservableList<Product> productList;

    @FXML
    public void initialize() {
        productRepository = new MysqlProductRepository();

        // Low stock alerter indicator
        productTable.setRowFactory(tv -> new TableRow<Product>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getStockQuantity() <= item.getMinStockLevel()) {
                    setStyle("-fx-background-color: #ffcccc;"); // Light red warning row
                } else {
                    setStyle("");
                }
            }
        });

        loadProducts();
    }

    private void loadProducts() {
        productList = FXCollections.observableArrayList(productRepository.findAll());
        productTable.setItems(productList);
    }

    @FXML
    private void handleSaveProduct() {
        try {
            String barcode = barcodeField.getText();
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int stock = Integer.parseInt(stockField.getText());

            if (barcode.isEmpty() || name.isEmpty()) {
                setStatus("Barcode and Name cannot be empty.", false);
                return;
            }

            Product product = new Product(0, barcode, name, price, stock);
            productRepository.save(product);

            setStatus("Product saved successfully!", true);
            clearFields();
            loadProducts(); // refresh table

        } catch (NumberFormatException e) {
            setStatus("Price and Stock must be valid numbers.", false);
        } catch (Exception e) {
            setStatus(e.getMessage(), false);
        }
    }

    @FXML
    private void handleDelete() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Please select a product to delete.", false);
            return;
        }

        productRepository.delete(selected.getId());
        productList.remove(selected);
        setStatus("Product deleted.", true);
    }

    private void setStatus(String text, boolean success) {
        statusLabel.setText(text);
        statusLabel.setStyle(success ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
    }

    private void clearFields() {
        barcodeField.clear();
        nameField.clear();
        priceField.clear();
        stockField.clear();
    }
}
