package com.pos.data;

import com.pos.core.domain.Order;
import com.pos.core.domain.OrderDetail;
import com.pos.core.repository.OrderRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class SqliteOrderRepository implements OrderRepository {

    @Override
    public Order save(Order order) {
        String insertOrderQuery = "INSERT INTO orders(order_date, total_amount) VALUES(?, ?)";
        String insertDetailQuery = "INSERT INTO order_details(order_id, product_id, product_name, quantity, unit_price) VALUES(?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Save Order
            try (PreparedStatement pstmt = conn.prepareStatement(insertOrderQuery, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setLong(1, order.getOrderDate().getTime());
                pstmt.setDouble(2, order.getTotalAmount());
                pstmt.executeUpdate();

                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        order.setId(generatedKeys.getInt(1));
                    } else {
                        throw new SQLException("Creating order failed, no ID obtained.");
                    }
                }
            }

            // Save Order Details
            try (PreparedStatement detailStmt = conn.prepareStatement(insertDetailQuery)) {
                for (OrderDetail detail : order.getDetails()) {
                    detail.setOrderId(order.getId()); // Set referencing ID
                    
                    detailStmt.setInt(1, detail.getOrderId());
                    detailStmt.setInt(2, detail.getProductId());
                    detailStmt.setString(3, detail.getProductName());
                    detailStmt.setInt(4, detail.getQuantity());
                    detailStmt.setDouble(5, detail.getUnitPrice());
                    detailStmt.addBatch();
                }
                detailStmt.executeBatch();
            }

            conn.commit(); // End transaction
            return order;

        } catch (SQLException e) {
            System.err.println("Error saving order: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return order;
    }

    @Override
    public Optional<Order> findById(int id) {
        String query = "SELECT * FROM orders WHERE id = ?";
        Order order = null;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    order = new Order(rs.getInt("id"), new Date(rs.getLong("order_date")));
                    order.setTotalAmount(rs.getDouble("total_amount"));
                }
            }

            if (order != null) {
                loadOrderDetails(conn, order);
                return Optional.of(order);
            }
        } catch (SQLException e) {
            System.err.println("Error finding order by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT * FROM orders";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Order order = new Order(rs.getInt("id"), new Date(rs.getLong("order_date")));
                order.setTotalAmount(rs.getDouble("total_amount"));
                loadOrderDetails(conn, order);
                orders.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Error finding all orders: " + e.getMessage());
        }
        return orders;
    }

    private void loadOrderDetails(Connection conn, Order order) throws SQLException {
        String query = "SELECT * FROM order_details WHERE order_id = ?";
        List<OrderDetail> details = new ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, order.getId());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    OrderDetail detail = new OrderDetail(
                            rs.getInt("id"),
                            rs.getInt("order_id"),
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price")
                    );
                    details.add(detail);
                }
            }
        }
        order.setDetails(details);
    }
}
