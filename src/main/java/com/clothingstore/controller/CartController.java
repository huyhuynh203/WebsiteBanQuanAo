package com.clothingstore.controller;

import com.clothingstore.dao.CartDAO;
import com.clothingstore.dao.ProductDetailDAO;
import com.clothingstore.entity.CartItem;
import com.clothingstore.entity.ProductDetail;
import com.clothingstore.entity.User;
import com.clothingstore.util.DbConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@WebServlet(name = "CartController", urlPatterns = {"/cart", "/cart/add", "/cart/update", "/cart/remove"})
public class CartController extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();
    private final ProductDetailDAO productDetailDAO = new ProductDetailDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        // Yêu cầu đăng nhập để xem giỏ hàng
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();

        if ("/cart/remove".equals(path)) {
            removeCartItem(request, response, currentUser.getId());
        } else {
            showCart(request, response, currentUser.getId());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();

        if ("/cart/add".equals(path)) {
            addToCart(request, response, currentUser.getId());
        } else if ("/cart/update".equals(path)) {
            updateCartItem(request, response);
        }
    }

    private void showCart(HttpServletRequest request, HttpServletResponse response, int userId)
            throws ServletException, IOException {
        List<CartItem> cartItems = cartDAO.getCartItems(userId);
        
        // Tính tổng tiền tạm tính
        double subTotal = 0;
        for (CartItem item : cartItems) {
            subTotal += item.getTotalAmount();
        }

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("subTotal", subTotal);
        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    private void addToCart(HttpServletRequest request, HttpServletResponse response, int userId)
            throws IOException {
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            String color = request.getParameter("color");
            String size = request.getParameter("size");
            int quantity = Integer.parseInt(request.getParameter("quantity"));

            // Tìm ID biến thể dựa vào productId, color, size
            int productDetailId = findProductDetailId(productId, color, size);

            if (productDetailId == -1) {
                // Biến thể không tồn tại
                response.sendRedirect(request.getContextPath() + "/product-detail?id=" + productId + "&error=variant_not_found");
                return;
            }

            // Kiểm tra tồn kho của biến thể
            ProductDetail detail = productDetailDAO.getById(productDetailId);
            if (detail == null || detail.getStock() < quantity) {
                response.sendRedirect(request.getContextPath() + "/product-detail?id=" + productId + "&error=out_of_stock");
                return;
            }

            // Thêm vào giỏ hàng
            boolean success = cartDAO.addToCart(userId, productDetailId, quantity);
            if (success) {
                response.sendRedirect(request.getContextPath() + "/cart?success=add_success");
            } else {
                response.sendRedirect(request.getContextPath() + "/product-detail?id=" + productId + "&error=add_failed");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/products");
        }
    }

    private void updateCartItem(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int cartItemId = Integer.parseInt(request.getParameter("cartItemId"));
            int quantity = Integer.parseInt(request.getParameter("quantity"));

            if (quantity <= 0) {
                cartDAO.removeCartItem(cartItemId);
            } else {
                // Kiểm tra xem số lượng cập nhật có vượt quá tồn kho không
                int detailId = getDetailIdByCartItemId(cartItemId);
                if (detailId != -1) {
                    ProductDetail detail = productDetailDAO.getById(detailId);
                    if (detail != null && detail.getStock() < quantity) {
                        response.sendRedirect(request.getContextPath() + "/cart?error=out_of_stock");
                        return;
                    }
                }
                cartDAO.updateQuantity(cartItemId, quantity);
            }
            response.sendRedirect(request.getContextPath() + "/cart?success=update_success");
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/cart");
        }
    }

    private void removeCartItem(HttpServletRequest request, HttpServletResponse response, int userId)
            throws IOException {
        try {
            int cartItemId = Integer.parseInt(request.getParameter("id"));
            cartDAO.removeCartItem(cartItemId);
            response.sendRedirect(request.getContextPath() + "/cart?success=remove_success");
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/cart");
        }
    }

    // Truy vấn phụ tìm ID biến thể từ cơ sở dữ liệu
    private int findProductDetailId(int productId, String color, String size) {
        String sql = "SELECT id FROM product_details WHERE product_id = ? AND color = ? AND size = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setString(2, color);
            ps.setString(3, size);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Truy vấn phụ lấy ID biến thể từ ID giỏ hàng
    private int getDetailIdByCartItemId(int cartItemId) {
        String sql = "SELECT product_detail_id FROM cart_items WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartItemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("product_detail_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}
