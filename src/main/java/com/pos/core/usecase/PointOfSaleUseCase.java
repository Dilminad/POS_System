package com.pos.core.usecase;

import com.pos.core.domain.Order;
import com.pos.core.domain.OrderDetail;
import com.pos.core.domain.Product;
import com.pos.core.repository.OrderRepository;
import com.pos.core.repository.ProductRepository;

import java.util.Date;
import java.util.Optional;

public class PointOfSaleUseCase {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public PointOfSaleUseCase(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public Order createNewOrder() {
        return new Order(0, new Date());
    }

    public void addProductToOrder(Order order, String barcode, int quantity) throws IllegalArgumentException {
        Optional<Product> productOpt = productRepository.findByBarcode(barcode);
        if (productOpt.isEmpty()) {
            throw new IllegalArgumentException("Product not found with barcode: " + barcode);
        }

        Product product = productOpt.get();
        if (product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Not enough stock for product: " + product.getName());
        }

        OrderDetail detail = new OrderDetail(0, order.getId(), product.getId(), product.getName(), quantity, product.getPrice());
        order.addDetail(detail);
    }

    public Order checkout(Order order) throws IllegalStateException {
        if (order.getDetails().isEmpty()) {
            throw new IllegalStateException("Order has no items.");
        }

        // Save order and update stock
        Order savedOrder = orderRepository.save(order);
        
        for (OrderDetail detail : order.getDetails()) {
            productRepository.updateStock(detail.getProductId(), -detail.getQuantity());
        }

        return savedOrder;
    }
}
