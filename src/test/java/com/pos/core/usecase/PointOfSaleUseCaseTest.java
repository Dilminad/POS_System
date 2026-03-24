package com.pos.core.usecase;

import com.pos.core.domain.Order;
import com.pos.core.domain.Product;
import com.pos.core.repository.OrderRepository;
import com.pos.core.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class PointOfSaleUseCaseTest {

    private PointOfSaleUseCase useCase;

    @BeforeEach
    void setUp() {
        ProductRepository productRepo = new ProductRepository() {
            public List<Product> findAll() {
                return null;
            }

            public Optional<Product> findById(int id) {
                return Optional.empty();
            }

            public Optional<Product> findByBarcode(String barcode) {
                if ("123".equals(barcode)) {
                    return Optional.of(new Product(1, "123", "Apple", 2.0, 10));
                }
                return Optional.empty();
            }

            public Product save(Product product) {
                return product;
            }

            public void delete(int id) {
            }

            public void updateStock(int productId, int quantityChange) {
            }
        };

        OrderRepository orderRepo = new OrderRepository() {
            public Order save(Order order) {
                order.setId(1);
                return order;
            }

            public Optional<Order> findById(int id) {
                return Optional.empty();
            }

            public List<Order> findAll() {
                return null;
            }
        };

        useCase = new PointOfSaleUseCase(productRepo, orderRepo);
    }

    @Test
    void testAddProductToOrderSuccess() {
        Order order = useCase.createNewOrder();
        useCase.addProductToOrder(order, "123", 2);

        assertEquals(1, order.getDetails().size());
        assertEquals(4.0, order.getTotalAmount());
    }

    @Test
    void testAddProductNotEnoughStock() {
        Order order = useCase.createNewOrder();
        assertThrows(IllegalArgumentException.class, () -> {
            useCase.addProductToOrder(order, "123", 20); // only 10 in stock
        });
    }

    @Test
    void testCheckoutSuccess() {
        Order order = useCase.createNewOrder();
        useCase.addProductToOrder(order, "123", 2);
        Order savedOrder = useCase.checkout(order);

        assertEquals(1, savedOrder.getId());
    }
}
