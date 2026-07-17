package com.clothingstore.dao;

import com.clothingstore.entity.CartItem;
import com.clothingstore.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    // Lấy danh sách sản phẩm trong giỏ hàng của người dùng
    public List<CartItem> getCartItems(int userId) {
        List<CartItem> list = new ArrayList<>();
        String sql = "SELECT ci.*, pd.product_id, pd.color, pd.size, p.name as product_name, p.price, p.discount_price, " +
                     "(SELECT pi.image_url FROM product_images pi WHERE pi.product_id = p.id AND pi.is_primary = 1 LIMIT 1) as image_url " +
                     "FROM cart_items ci " +
                     "JOIN product_details pd ON ci.product_detail_id = pd.id " +
                     "JOIN products p ON pd.product_id = p.id " +
                     "WHERE ci.user_id = ? " +
                     "ORDER BY ci.created_at DESC";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItem item = new CartItem();
                    item.setId(rs.getInt("id"));
                    item.setUserId(rs.getInt("user_id"));
                    item.setProductDetailId(rs.getInt("product_detail_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setCreatedAt(rs.getTimestamp("created_at"));
                    
                    item.setProductId(rs.getInt("product_id"));
                    item.setColor(rs.getString("color"));
                    item.setSize(rs.getString("size"));
                    item.setProductName(rs.getString("product_name"));
                    item.setPrice(rs.getDouble("price"));
                    
                    double dPrice = rs.getDouble("discount_price");
                    item.setDiscountPrice(rs.wasNull() ? null : dPrice);
                    item.setImageUrl(rs.getString("image_url"));
                    list.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm sản phẩm vào giỏ hàng
    public boolean addToCart(int userId, int productDetailId, int quantity) {
        // Kiểm tra xem sản phẩm biến thể này đã có trong giỏ hàng chưa
        String checkSql = "SELECT id, quantity FROM cart_items WHERE user_id = ? AND product_detail_id = ?";
        try (Connection conn = DbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int existingId = -1;
                int existingQty = 0;
                try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                    psCheck.setInt(1, userId);
                    psCheck.setInt(2, productDetailId);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (rs.next()) {
                            existingId = rs.getInt("id");
                            existingQty = rs.getInt("quantity");
                        }
                    }
                }

                if (existingId != -1) {
                    // Nếu đã có, cộng thêm số lượng
                    String updateSql = "UPDATE cart_items SET quantity = ? WHERE id = ?";
                    try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                        psUpdate.setInt(1, existingQty + quantity);
                        psUpdate.setInt(2, existingId);
                        psUpdate.executeUpdate();
                    }
                } else {
                    // Nếu chưa có, chèn dòng mới
                    String insertSql = "INSERT INTO cart_items (user_id, product_detail_id, quantity) VALUES (?, ?, ?)";
                    try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                        psInsert.setInt(1, userId);
                        psInsert.setInt(2, productDetailId);
                        psInsert.setInt(3, quantity);
                        psInsert.executeUpdate();
                    }
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Cập nhật số lượng
    public boolean updateQuantity(int cartItemId, int quantity) {
        String sql = "UPDATE cart_items SET quantity = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Xóa sản phẩm khỏi giỏ hàng
    public boolean removeCartItem(int cartItemId) {
        String sql = "DELETE FROM cart_items WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartItemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Xóa sạch giỏ hàng (sau khi đặt hàng thành công)
    public boolean clearCart(int userId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
