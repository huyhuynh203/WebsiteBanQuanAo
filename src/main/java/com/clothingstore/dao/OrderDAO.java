package com.clothingstore.dao;

import com.clothingstore.entity.CartItem;
import com.clothingstore.entity.Order;
import com.clothingstore.entity.OrderDetail;
import com.clothingstore.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // Tạo đơn hàng (Chạy Transaction)
    public boolean createOrder(Order order, List<CartItem> cartItems) {
        String insertOrderSql = "INSERT INTO orders (user_id, fullname, phone, address, note, total_price, payment_method, payment_status, order_status, discount_code) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', ?)";
        String insertDetailSql = "INSERT INTO order_details (order_id, product_detail_id, product_name, color, size, price, quantity) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateStockSql = "UPDATE product_details SET stock = stock - ? WHERE id = ? AND stock >= ?";
        String updateDiscountSql = "UPDATE discount_codes SET uses_count = uses_count + 1 WHERE code = ? AND uses_count < max_uses";
        String clearCartSql = "DELETE FROM cart_items WHERE user_id = ?";

        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            int orderId = -1;
            // 1. Thêm vào bảng orders
            try (PreparedStatement psOrder = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setInt(1, order.getUserId());
                psOrder.setString(2, order.getFullname());
                psOrder.setString(3, order.getPhone());
                psOrder.setString(4, order.getAddress());
                psOrder.setString(5, order.getNote());
                psOrder.setDouble(6, order.getTotalPrice());
                psOrder.setString(7, order.getPaymentMethod());
                psOrder.setString(8, order.getPaymentStatus());
                psOrder.setString(9, order.getDiscountCode());
                psOrder.executeUpdate();

                try (ResultSet rs = psOrder.getGeneratedKeys()) {
                    if (rs.next()) {
                        orderId = rs.getInt(1);
                    }
                }
            }

            if (orderId == -1) {
                conn.rollback();
                return false;
            }

            // 2. Duyệt giỏ hàng thêm chi tiết đơn & trừ tồn kho
            for (CartItem item : cartItems) {
                // Trừ kho hàng
                try (PreparedStatement psStock = conn.prepareStatement(updateStockSql)) {
                    psStock.setInt(1, item.getQuantity());
                    psStock.setInt(2, item.getProductDetailId());
                    psStock.setInt(3, item.getQuantity());
                    int updatedRows = psStock.executeUpdate();
                    if (updatedRows == 0) {
                        // Không đủ hàng hoặc biến thể không tồn tại
                        conn.rollback();
                        return false;
                    }
                }

                // Thêm chi tiết đơn hàng
                try (PreparedStatement psDetail = conn.prepareStatement(insertDetailSql)) {
                    psDetail.setInt(1, orderId);
                    psDetail.setInt(2, item.getProductDetailId());
                    psDetail.setString(3, item.getProductName());
                    psDetail.setString(4, item.getColor());
                    psDetail.setString(5, item.getSize());
                    psDetail.setDouble(6, item.getActualPrice());
                    psDetail.setInt(7, item.getQuantity());
                    psDetail.executeUpdate();
                }
            }

            // 3. Nếu có mã giảm giá thì cập nhật số lần sử dụng
            if (order.getDiscountCode() != null && !order.getDiscountCode().trim().isEmpty()) {
                try (PreparedStatement psDiscount = conn.prepareStatement(updateDiscountSql)) {
                    psDiscount.setString(1, order.getDiscountCode());
                    int updatedDiscount = psDiscount.executeUpdate();
                    if (updatedDiscount == 0) {
                        // Mã giảm giá hết lượt dùng
                        conn.rollback();
                        return false;
                    }
                }
            }

            // 4. Xóa giỏ hàng
            try (PreparedStatement psClearCart = conn.prepareStatement(clearCartSql)) {
                psClearCart.setInt(1, order.getUserId());
                psClearCart.executeUpdate();
            }

            conn.commit(); // Thành công thì Commit
            order.setId(orderId);
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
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
        return false;
    }

    // Lấy lịch sử đơn hàng của người dùng
    public List<Order> getOrdersByUser(int userId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapOrder(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy toàn bộ đơn hàng (Admin)
    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.username FROM orders o JOIN users u ON o.user_id = u.id ORDER BY o.created_at DESC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order order = mapOrder(rs);
                order.setUsername(rs.getString("username"));
                list.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Xem chi tiết một đơn hàng
    public Order getOrderById(int id) {
        String sql = "SELECT o.*, u.username FROM orders o JOIN users u ON o.user_id = u.id WHERE o.id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setUsername(rs.getString("username"));
                    order.setOrderDetails(getOrderDetails(id));
                    return order;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Thay đổi trạng thái đơn hàng (Có hoàn lại kho nếu Hủy đơn)
    public boolean updateOrderStatus(int orderId, String status) {
        String updateStatusSql = "UPDATE orders SET order_status = ? WHERE id = ?";
        String getDetailsSql = "SELECT product_detail_id, quantity FROM order_details WHERE order_id = ?";
        String restoreStockSql = "UPDATE product_details SET stock = stock + ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Cập nhật trạng thái đơn
            try (PreparedStatement psUpdate = conn.prepareStatement(updateStatusSql)) {
                psUpdate.setString(1, status);
                psUpdate.setInt(2, orderId);
                int updated = psUpdate.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // 2. Nếu trạng thái là CANCELLED (Đã hủy đơn), hoàn trả số lượng vào kho hàng
            if ("CANCELLED".equalsIgnoreCase(status)) {
                List<OrderDetail> details = new ArrayList<>();
                try (PreparedStatement psGet = conn.prepareStatement(getDetailsSql)) {
                    psGet.setInt(1, orderId);
                    try (ResultSet rs = psGet.executeQuery()) {
                        while (rs.next()) {
                            OrderDetail od = new OrderDetail();
                            od.setProductDetailId(rs.getInt("product_detail_id"));
                            od.setQuantity(rs.getInt("quantity"));
                            details.add(od);
                        }
                    }
                }

                for (OrderDetail od : details) {
                    try (PreparedStatement psRestore = conn.prepareStatement(restoreStockSql)) {
                        psRestore.setInt(1, od.getQuantity());
                        psRestore.setInt(2, od.getProductDetailId());
                        psRestore.executeUpdate();
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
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
        return false;
    }

    public boolean updatePaymentStatus(int orderId, String status) {
        String sql = "UPDATE orders SET payment_status = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setFullname(rs.getString("fullname"));
        order.setPhone(rs.getString("phone"));
        order.setAddress(rs.getString("address"));
        order.setNote(rs.getString("note"));
        order.setTotalPrice(rs.getDouble("total_price"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setPaymentStatus(rs.getString("payment_status"));
        order.setOrderStatus(rs.getString("order_status"));
        order.setDiscountCode(rs.getString("discount_code"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        order.setUpdatedAt(rs.getTimestamp("updated_at"));
        return order;
    }

    private List<OrderDetail> getOrderDetails(int orderId) {
        List<OrderDetail> list = new ArrayList<>();
        String sql = "SELECT od.*, " +
                "(SELECT pi.image_url FROM product_images pi JOIN product_details pd ON pi.product_id = pd.product_id WHERE pd.id = od.product_detail_id AND pi.is_primary = 1 LIMIT 1) as image_url " +
                "FROM order_details od WHERE od.order_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderDetail od = new OrderDetail();
                    od.setId(rs.getInt("id"));
                    od.setOrderId(rs.getInt("order_id"));
                    od.setProductDetailId(rs.getInt("product_detail_id"));
                    od.setProductName(rs.getString("product_name"));
                    od.setColor(rs.getString("color"));
                    od.setSize(rs.getString("size"));
                    od.setPrice(rs.getDouble("price"));
                    od.setQuantity(rs.getInt("quantity"));
                    od.setImageUrl(rs.getString("image_url"));
                    list.add(od);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Order> getUnpaidOnlineOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE payment_method = 'ONLINE' AND payment_status = 'UNPAID' AND order_status != 'CANCELLED' ORDER BY id DESC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setUserId(rs.getInt("user_id"));
                order.setFullname(rs.getString("fullname"));
                order.setPhone(rs.getString("phone"));
                order.setAddress(rs.getString("address"));
                order.setNote(rs.getString("note"));
                order.setTotalPrice(rs.getDouble("total_price"));
                order.setPaymentMethod(rs.getString("payment_method"));
                order.setPaymentStatus(rs.getString("payment_status"));
                order.setOrderStatus(rs.getString("order_status"));
                order.setCreatedAt(rs.getTimestamp("created_at"));
                order.setDiscountCode(rs.getString("discount_code"));
                list.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
