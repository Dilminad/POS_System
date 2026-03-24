package com.pos.data;

import com.pos.core.domain.Promotion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MysqlPromotionRepository {

    public List<Promotion> findAll() {
        List<Promotion> promotions = new ArrayList<>();
        String query = "SELECT * FROM promotions ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                promotions.add(extractPromotion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return promotions;
    }

    public Optional<Promotion> findByCode(String code) {
        String query = "SELECT * FROM promotions WHERE code = ?";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, code.toUpperCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extractPromotion(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public void save(Promotion promotion) {
        String query = "INSERT INTO promotions (code, discount_percentage, valid_until, active) VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE discount_percentage = ?, valid_until = ?, active = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, promotion.getCode().toUpperCase());
            pstmt.setBigDecimal(2, promotion.getDiscountPercentage());
            pstmt.setDate(3,
                    promotion.getValidUntil() != null ? java.sql.Date.valueOf(promotion.getValidUntil()) : null);
            pstmt.setBoolean(4, promotion.isActive());

            // For Update on Duplicate Key
            pstmt.setBigDecimal(5, promotion.getDiscountPercentage());
            pstmt.setDate(6,
                    promotion.getValidUntil() != null ? java.sql.Date.valueOf(promotion.getValidUntil()) : null);
            pstmt.setBoolean(7, promotion.isActive());

            pstmt.executeUpdate();

            if (promotion.getId() == 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        promotion.setId(generatedKeys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deactivate(int id) {
        String query = "UPDATE promotions SET active = false WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Promotion extractPromotion(ResultSet rs) throws SQLException {
        return new Promotion(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getBigDecimal("discount_percentage"),
                rs.getDate("valid_until") != null ? rs.getDate("valid_until").toLocalDate() : null,
                rs.getBoolean("active"),
                rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
    }
}
