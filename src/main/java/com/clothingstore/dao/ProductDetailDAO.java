package com.clothingstore.dao;

import com.clothingstore.entity.ProductDetail;
import com.clothingstore.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDetailDAO {

    public List<ProductDetail> getByProductId(int productId) {
        List<ProductDetail> list = new ArrayList<>();
        String sql = "SELECT * FROM product_details WHERE product_id = ? ORDER BY size, color";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductDetail(
                        rs.getInt("id"),
                        rs.getInt("product_id"),
                        rs.getString("color"),
                        rs.getString("size"),
                        rs.getInt("stock")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public ProductDetail getById(int id) {
        String sql = "SELECT * FROM product_details WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ProductDetail(
                        rs.getInt("id"),
                        rs.getInt("product_id"),
                        rs.getString("color"),
                        rs.getString("size"),
                        rs.getInt("stock")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(ProductDetail detail) {
        String sql = "INSERT INTO product_details (product_id, color, size, stock) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE stock = stock + VALUES(stock)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detail.getProductId());
            ps.setString(2, detail.getColor());
            ps.setString(3, detail.getSize());
            ps.setInt(4, detail.getStock());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(ProductDetail detail) {
        String sql = "UPDATE product_details SET color = ?, size = ?, stock = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, detail.getColor());
            ps.setString(2, detail.getSize());
            ps.setInt(3, detail.getStock());
            ps.setInt(4, detail.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM product_details WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStock(int id, int stockChange) {
        String sql = "UPDATE product_details SET stock = stock + ? WHERE id = ? AND stock + ? >= 0";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stockChange);
            ps.setInt(2, id);
            ps.setInt(3, stockChange);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Lấy danh sách toàn bộ màu sắc phục vụ bộ lọc sidebar
    public List<String> getAllColors() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT color FROM product_details ORDER BY color";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("color"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy danh sách toàn bộ size phục vụ bộ lọc sidebar
    public List<String> getAllSizes() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT size FROM product_details ORDER BY size";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("size"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
