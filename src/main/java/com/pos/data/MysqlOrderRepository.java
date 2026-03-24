package com.pos.data;

import com.pos.core.domain.Order;
import com.pos.core.domain.OrderDetail;
import com.pos.core.repository.OrderRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MysqlOrderRepository implements OrderRepository {

    @Override
    public Order save(Order order) {
        String insertOrder = "INSERT INTO orders(user_id, total_amount) VALUES(?, ?)";
        String insertDetail = "INSERT INTO order_details(order_id, product_id, product_name, quantity, unit_price) VALUES(?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // Assume Admin user ID 1 temporarily if no user context injected, usually we'd
            // pass user ID in Order domain.
            // Let's hardcode 1 for now or better, update UserSession injected later.
            try (PreparedStatement orderStmt = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                // Hardcoded user_id=1 for now, will map to UserSession shortly if needed
                orderStmt.setInt(1, 1);
                orderStmt.setDouble(2, order.getTotalAmount());
                orderStmt.executeUpdate();

                try (ResultSet keys = orderStmt.getGeneratedKeys()) {
                    if (keys.next())
                        order.setId(keys.getInt(1));
                }
            }

            try (PreparedStatement detailStmt = conn.prepareStatement(insertDetail)) {
                for (OrderDetail detail : order.getDetails()) {
                    detailStmt.setInt(1, order.getId());
                    detailStmt.setInt(2, detail.getProductId());
                    detailStmt.setString(3, detail.getProductName());
                    detailStmt.setInt(4, detail.getQuantity());
                    detailStmt.setDouble(5, detail.getUnitPrice());
                    detailStmt.addBatch();
                }
                detailStmt.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                if (conn != null)
                    conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return order;
    }

    @Override
    public Optional<Order> findById(int id) {
        return Optional.empty(); // Omitted for brevity
    }

    @Override
    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT * FROM orders ORDER BY order_date DESC";
        try (Connection conn = DatabaseConfig.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setOrderDate(rs.getTimestamp("order_date"));
                order.setTotalAmount(rs.getDouble("total_amount"));
                // User ID mapping would go here if Order domain model supports it
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }
}
