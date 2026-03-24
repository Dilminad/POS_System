package com.pos.core.repository;

import com.pos.core.domain.Order;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(int id);
    List<Order> findAll();
}
