package com.clothingstore.controller;

import com.clothingstore.dao.OrderDAO;
import com.clothingstore.dao.ProductDAO;
import com.clothingstore.dao.UserDAO;
import com.clothingstore.entity.Order;
import com.clothingstore.entity.Product;
import com.clothingstore.entity.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminController", urlPatterns = {
    "/admin/dashboard", 
    "/admin/orders", 
    "/admin/orders/status", 
    "/admin/orders/delete",
    "/admin/products", 
    "/admin/products/add", 
    "/admin/products/edit", 
    "/admin/products/delete"
})
public class AdminController extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        // Bảo mật: Kiểm tra xem người dùng đã đăng nhập và có quyền ADMIN không
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản trị.");
            return;
        }

        String path = request.getServletPath();

        if ("/admin/dashboard".equals(path)) {
            showDashboard(request, response);
        } else if ("/admin/orders".equals(path)) {
            showOrders(request, response);
        } else if ("/admin/products".equals(path)) {
            showProducts(request, response);
        } else if ("/admin/products/delete".equals(path)) {
            deleteProduct(request, response);
        } else if ("/admin/orders/delete".equals(path)) {
            deleteOrder(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền thực hiện thao tác này.");
            return;
        }

        String path = request.getServletPath();
        if ("/admin/orders/status".equals(path)) {
            updateOrderStatus(request, response);
        } else if ("/admin/products/add".equals(path)) {
            addProduct(request, response);
        } else if ("/admin/products/edit".equals(path)) {
            editProduct(request, response);
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Order> orders = orderDAO.getAllOrders();
        List<Product> products = productDAO.getAllForAdmin();
        List<User> users = userDAO.getAllUsers();

        // Tính doanh thu & thống kê
        double totalRevenue = 0;
        int pendingOrders = 0;
        int completedOrders = 0;

        for (Order o : orders) {
            if ("DELIVERED".equalsIgnoreCase(o.getOrderStatus())) {
                totalRevenue += o.getTotalPrice();
                completedOrders++;
            } else if ("PENDING".equalsIgnoreCase(o.getOrderStatus())) {
                pendingOrders++;
            }
        }

        request.setAttribute("totalRevenue", totalRevenue);
        request.setAttribute("totalOrders", orders.size());
        request.setAttribute("pendingOrders", pendingOrders);
        request.setAttribute("completedOrders", completedOrders);
        request.setAttribute("totalProducts", products.size());
        request.setAttribute("totalUsers", users.size());

        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }

    private void showOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Order> orders = orderDAO.getAllOrders();
        request.setAttribute("orders", orders);
        request.getRequestDispatcher("/admin/orders.jsp").forward(request, response);
    }

    private void showProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Product> products = productDAO.getAllForAdmin();
        request.setAttribute("products", products);
        request.getRequestDispatcher("/admin/products.jsp").forward(request, response);
    }

    private void updateOrderStatus(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            String status = request.getParameter("status");
            String paymentStatus = request.getParameter("paymentStatus");

            if (status != null && !status.isEmpty()) {
                orderDAO.updateOrderStatus(orderId, status);
                
                // Nếu trạng thái đơn hàng là DELIVERED (Đã giao), tự động đánh dấu thanh toán là PAID
                if ("DELIVERED".equalsIgnoreCase(status)) {
                    orderDAO.updatePaymentStatus(orderId, "PAID");
                }
            }

            if (paymentStatus != null && !paymentStatus.isEmpty()) {
                orderDAO.updatePaymentStatus(orderId, paymentStatus);
            }

            response.sendRedirect(request.getContextPath() + "/admin/orders?success=status_updated");
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/orders");
        }
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            productDAO.clearProductImages(id);
            productDAO.delete(id);
            response.sendRedirect(request.getContextPath() + "/admin/products?success=product_deleted");
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/products");
        }
    }

    private void deleteOrder(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            orderDAO.delete(id);
            response.sendRedirect(request.getContextPath() + "/admin/orders?success=order_deleted");
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/orders");
        }
    }

    private void addProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            double price = Double.parseDouble(request.getParameter("price"));
            String discountStr = request.getParameter("discountPrice");
            Double discountPrice = (discountStr == null || discountStr.isEmpty()) ? null : Double.parseDouble(discountStr);
            int brandId = Integer.parseInt(request.getParameter("brandId"));
            int categoryId = Integer.parseInt(request.getParameter("categoryId"));
            boolean isNew = "true".equals(request.getParameter("isNew"));
            boolean isBestSeller = "true".equals(request.getParameter("isBestSeller"));
            String status = request.getParameter("status");
            String imageUrl = request.getParameter("imageUrl");

            Product p = new Product();
            p.setName(name);
            p.setDescription(description);
            p.setPrice(price);
            p.setDiscountPrice(discountPrice);
            p.setBrandId(brandId);
            p.setCategoryId(categoryId);
            p.setNew(isNew);
            p.setBestSeller(isBestSeller);
            p.setStatus(status);

            int newId = productDAO.insert(p);
            if (newId > 0) {
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    com.clothingstore.entity.ProductImage img = new com.clothingstore.entity.ProductImage(0, newId, imageUrl, true);
                    productDAO.addProductImage(img);
                }
                productDAO.addProductVariant(new com.clothingstore.entity.ProductDetail(0, newId, "Đen", "M", 50));
                productDAO.addProductVariant(new com.clothingstore.entity.ProductDetail(0, newId, "Đen", "L", 50));
                productDAO.addProductVariant(new com.clothingstore.entity.ProductDetail(0, newId, "Trắng", "M", 50));
                productDAO.addProductVariant(new com.clothingstore.entity.ProductDetail(0, newId, "Trắng", "L", 50));
            }
            response.sendRedirect(request.getContextPath() + "/admin/products?success=product_added");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/products?error=add_failed");
        }
    }

    private void editProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            double price = Double.parseDouble(request.getParameter("price"));
            String discountStr = request.getParameter("discountPrice");
            Double discountPrice = (discountStr == null || discountStr.isEmpty()) ? null : Double.parseDouble(discountStr);
            int brandId = Integer.parseInt(request.getParameter("brandId"));
            int categoryId = Integer.parseInt(request.getParameter("categoryId"));
            boolean isNew = "true".equals(request.getParameter("isNew"));
            boolean isBestSeller = "true".equals(request.getParameter("isBestSeller"));
            String status = request.getParameter("status");
            String imageUrl = request.getParameter("imageUrl");

            Product p = new Product();
            p.setId(id);
            p.setName(name);
            p.setDescription(description);
            p.setPrice(price);
            p.setDiscountPrice(discountPrice);
            p.setBrandId(brandId);
            p.setCategoryId(categoryId);
            p.setNew(isNew);
            p.setBestSeller(isBestSeller);
            p.setStatus(status);

            productDAO.update(p);
            
            if (imageUrl != null && !imageUrl.isEmpty()) {
                productDAO.clearProductImages(id);
                com.clothingstore.entity.ProductImage img = new com.clothingstore.entity.ProductImage(0, id, imageUrl, true);
                productDAO.addProductImage(img);
            }
            response.sendRedirect(request.getContextPath() + "/admin/products?success=product_updated");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/products?error=edit_failed");
        }
    }
}
