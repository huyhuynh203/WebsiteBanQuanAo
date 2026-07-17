package com.clothingstore.controller;

import com.clothingstore.dao.OrderDAO;
import com.clothingstore.entity.Order;
import com.clothingstore.entity.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "OrderHistoryController", urlPatterns = {"/orders", "/orders/cancel"})
public class OrderHistoryController extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();

        if ("/orders/cancel".equals(path)) {
            cancelOrder(request, response, currentUser.getId());
        } else {
            showOrders(request, response, currentUser.getId());
        }
    }

    private void showOrders(HttpServletRequest request, HttpServletResponse response, int userId)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");
        
        if (idParam != null && !idParam.isEmpty()) {
            // Xem chi tiết một đơn hàng cụ thể
            try {
                int orderId = Integer.parseInt(idParam);
                Order order = orderDAO.getOrderById(orderId);
                
                // Bảo mật: Đảm bảo đơn hàng thuộc về user hiện tại
                if (order != null && order.getUserId() == userId) {
                    request.setAttribute("order", order);
                    request.getRequestDispatcher("/order-detail.jsp").forward(request, response);
                } else {
                    response.sendRedirect(request.getContextPath() + "/orders");
                }
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/orders");
            }
        } else {
            // Xem danh sách toàn bộ đơn hàng
            List<Order> orders = orderDAO.getOrdersByUser(userId);
            request.setAttribute("orders", orders);
            request.getRequestDispatcher("/orders.jsp").forward(request, response);
        }
    }

    private void cancelOrder(HttpServletRequest request, HttpServletResponse response, int userId)
            throws IOException {
        try {
            int orderId = Integer.parseInt(request.getParameter("id"));
            Order order = orderDAO.getOrderById(orderId);

            // Kiểm tra bảo mật đơn hàng thuộc về user và trạng thái đơn đang là PENDING
            if (order != null && order.getUserId() == userId && "PENDING".equalsIgnoreCase(order.getOrderStatus())) {
                boolean success = orderDAO.updateOrderStatus(orderId, "CANCELLED");
                if (success) {
                    response.sendRedirect(request.getContextPath() + "/orders?success=cancel_ok");
                } else {
                    response.sendRedirect(request.getContextPath() + "/orders?error=cancel_failed");
                }
            } else {
                response.sendRedirect(request.getContextPath() + "/orders?error=invalid_cancel");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/orders");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
