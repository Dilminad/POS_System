package com.pos.core.repository;

import com.pos.core.domain.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findById(int id);
    Optional<Product> findByBarcode(String barcode);
    Product save(Product product);
    void delete(int id);
    void updateStock(int productId, int quantityChange);
}
