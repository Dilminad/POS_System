package com.pos.ui.desktop;

import com.pos.core.domain.Order;
import com.pos.core.domain.Product;
import com.pos.core.repository.OrderRepository;
import com.pos.core.repository.ProductRepository;
import com.pos.core.usecase.PointOfSaleUseCase;
import com.pos.data.MysqlOrderRepository;
import com.pos.data.MysqlProductRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class MainController {

    @FXML
    private TextField barcodeField;
    @FXML
    private TextField quantityField;
    @FXML
    private ListView<String> cartListView;
    @FXML
    private Label totalLabel;
    @FXML
    private Label statusLabel;

    private PointOfSaleUseCase posUseCase;
    private Order currentOrder;
    private ObservableList<String> cartItems;

    @FXML
    public void initialize() {
        ProductRepository productRepo = new MysqlProductRepository();
        OrderRepository orderRepo = new MysqlOrderRepository();
        posUseCase = new PointOfSaleUseCase(productRepo, orderRepo);

        cartItems = FXCollections.observableArrayList();
        cartListView.setItems(cartItems);

        startNewOrder();

        // Ensure a dummy product exists for testing since we don't have a product
        // management UI yet
        if (productRepo.findByBarcode("001").isEmpty()) {
            productRepo.save(new Product(0, "001", "Test Product", 10.50, 100));
        }
    }

    private void startNewOrder() {
        currentOrder = posUseCase.createNewOrder();
        cartItems.clear();
        updateTotal();
        statusLabel.setText("New Order Started");
    }

    @FXML
    private void handleAddProduct() {
        String barcode = barcodeField.getText();
        String qtyStr = quantityField.getText();

        if (barcode.isEmpty() || qtyStr.isEmpty()) {
            statusLabel.setText("Please enter barcode and quantity.");
            return;
        }

        try {
            int quantity = Integer.parseInt(qtyStr);
            posUseCase.addProductToOrder(currentOrder, barcode, quantity);

            // Refresh view
            cartItems.clear();
            currentOrder.getDetails().forEach(detail -> {
                cartItems.add(detail.getProductName() + " - Qty: " + detail.getQuantity() + " - Subtotal: $"
                        + detail.getSubTotal());
            });
            updateTotal();
            statusLabel.setText("Product added.");
            barcodeField.clear();
            quantityField.setText("1");
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid quantity format.");
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleCheckout() {
        try {
            posUseCase.checkout(currentOrder);
            statusLabel.setText("Checkout successful! Total: $" + currentOrder.getTotalAmount());
            startNewOrder(); // Start next order immediately
        } catch (IllegalStateException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private void updateTotal() {
        totalLabel.setText("Total: $" + currentOrder.getTotalAmount());
    }
}
