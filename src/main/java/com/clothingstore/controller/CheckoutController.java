package com.clothingstore.controller;

import com.clothingstore.dao.CartDAO;
import com.clothingstore.dao.DiscountCodeDAO;
import com.clothingstore.dao.OrderDAO;
import com.clothingstore.entity.CartItem;
import com.clothingstore.entity.DiscountCode;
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

@WebServlet(name = "CheckoutController", urlPatterns = {
    "/checkout", 
    "/checkout/submit", 
    "/checkout/payment", 
    "/checkout/payment/complete", 
    "/checkout/payment/status", 
    "/checkout/payment/simulate-transfer",
    "/checkout/payment/bank-simulator",
    "/checkout/payment/bank-simulator/trigger"
})
public class CheckoutController extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();
    private final DiscountCodeDAO discountCodeDAO = new DiscountCodeDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        
        // Các route không cần đăng nhập user (Dành cho việc kiểm tra trạng thái và Giả lập ngân hàng ở tab ẩn danh/trình duyệt khác)
        if ("/checkout/payment/status".equals(path)) {
            checkPaymentStatus(request, response);
            return;
        } else if ("/checkout/payment/bank-simulator".equals(path)) {
            showBankSimulator(request, response);
            return;
        }

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if ("/checkout/payment".equals(path)) {
            showPaymentPage(request, response, currentUser);
            return;
        }

        List<CartItem> cartItems = cartDAO.getCartItems(currentUser.getId());
        if (cartItems.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        double subTotal = 0;
        for (CartItem item : cartItems) {
            subTotal += item.getTotalAmount();
        }

        String discountCodeStr = request.getParameter("code");
        DiscountCode discountCode = null;
        double discountAmount = 0;
        String errorMessage = null;

        if (discountCodeStr != null && !discountCodeStr.trim().isEmpty()) {
            discountCode = discountCodeDAO.getByCode(discountCodeStr.trim());
            if (discountCode != null && discountCode.isValid()) {
                discountAmount = discountCode.calculateDiscount(subTotal);
            } else {
                errorMessage = "Mã giảm giá không hợp lệ hoặc đã hết lượt sử dụng.";
            }
        }

        double grandTotal = Math.max(0, subTotal - discountAmount);

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("subTotal", subTotal);
        request.setAttribute("discountCode", discountCode);
        request.setAttribute("discountAmount", discountAmount);
        request.setAttribute("grandTotal", grandTotal);
        request.setAttribute("errorMessage", errorMessage);

        request.getRequestDispatcher("/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        
        // Route kích hoạt giả lập thanh toán không cần đăng nhập
        if ("/checkout/payment/bank-simulator/trigger".equals(path)) {
            triggerBankSimulation(request, response);
            return;
        }

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if ("/checkout/submit".equals(path)) {
            submitOrder(request, response, currentUser);
        } else if ("/checkout/payment/complete".equals(path)) {
            completePayment(request, response, currentUser);
        } else if ("/checkout/payment/simulate-transfer".equals(path)) {
            simulateTransfer(request, response);
        } else {
            doGet(request, response);
        }
    }

    private void submitOrder(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws IOException {
        String fullname = request.getParameter("fullname");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String note = request.getParameter("note");
        String paymentMethod = request.getParameter("paymentMethod");
        String discountCodeStr = request.getParameter("discountCode");

        if (fullname == null || fullname.trim().isEmpty() ||
            phone == null || phone.trim().isEmpty() ||
            address == null || address.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/checkout?error=missing_info");
            return;
        }

        List<CartItem> cartItems = cartDAO.getCartItems(currentUser.getId());
        if (cartItems.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        double subTotal = 0;
        for (CartItem item : cartItems) {
            subTotal += item.getTotalAmount();
        }

        double discountAmount = 0;
        if (discountCodeStr != null && !discountCodeStr.trim().isEmpty()) {
            DiscountCode dc = discountCodeDAO.getByCode(discountCodeStr.trim());
            if (dc != null && dc.isValid()) {
                discountAmount = dc.calculateDiscount(subTotal);
            }
        }

        double grandTotal = Math.max(0, subTotal - discountAmount);

        Order order = new Order();
        order.setUserId(currentUser.getId());
        order.setFullname(fullname.trim());
        order.setPhone(phone.trim());
        order.setAddress(address.trim());
        order.setNote(note);
        order.setTotalPrice(grandTotal);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus("UNPAID");
        order.setDiscountCode(discountCodeStr);

        boolean success = orderDAO.createOrder(order, cartItems);
        if (success) {
            if ("ONLINE".equalsIgnoreCase(paymentMethod)) {
                response.sendRedirect(request.getContextPath() + "/checkout/payment?orderId=" + order.getId());
            } else {
                response.sendRedirect(request.getContextPath() + "/orders?success=order_placed");
            }
        } else {
            response.sendRedirect(request.getContextPath() + "/checkout?code=" + (discountCodeStr != null ? discountCodeStr : "") + "&error=checkout_failed");
        }
    }

    private void showPaymentPage(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws ServletException, IOException {
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            Order order = orderDAO.getOrderById(orderId);

            if (order == null || order.getUserId() != currentUser.getId() || "PAID".equalsIgnoreCase(order.getPaymentStatus())) {
                response.sendRedirect(request.getContextPath() + "/orders");
                return;
            }

            request.setAttribute("order", order);
            request.getRequestDispatcher("/payment.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/orders");
        }
    }

    private void completePayment(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws IOException {
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            Order order = orderDAO.getOrderById(orderId);

            if (order != null && order.getUserId() == currentUser.getId()) {
                orderDAO.updatePaymentStatus(orderId, "PAID");
                orderDAO.updateOrderStatus(orderId, "CONFIRMED");
                response.sendRedirect(request.getContextPath() + "/orders?success=payment_completed");
            } else {
                response.sendRedirect(request.getContextPath() + "/orders");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/orders");
        }
    }

    private void checkPaymentStatus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            Order order = orderDAO.getOrderById(orderId);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            if (order != null) {
                response.getWriter().write("{\"status\":\"" + order.getPaymentStatus() + "\"}");
            } else {
                response.getWriter().write("{\"status\":\"NOT_FOUND\"}");
            }
        } catch (NumberFormatException e) {
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":\"ERROR\"}");
        }
    }

    private void simulateTransfer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            Order order = orderDAO.getOrderById(orderId);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            if (order != null) {
                orderDAO.updatePaymentStatus(orderId, "PAID");
                orderDAO.updateOrderStatus(orderId, "CONFIRMED");
                response.getWriter().write("{\"success\":true}");
            } else {
                response.getWriter().write("{\"success\":false}");
            }
        } catch (NumberFormatException e) {
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false}");
        }
    }

    private void showBankSimulator(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Order> unpaidOrders = orderDAO.getUnpaidOnlineOrders();
        request.setAttribute("unpaidOrders", unpaidOrders);
        request.getRequestDispatcher("/bank-simulator.jsp").forward(request, response);
    }

    private void triggerBankSimulation(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            Order order = orderDAO.getOrderById(orderId);
            if (order != null) {
                orderDAO.updatePaymentStatus(orderId, "PAID");
                orderDAO.updateOrderStatus(orderId, "CONFIRMED");
                response.sendRedirect(request.getContextPath() + "/checkout/payment/bank-simulator?success=1");
            } else {
                response.sendRedirect(request.getContextPath() + "/checkout/payment/bank-simulator?error=not_found");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/checkout/payment/bank-simulator?error=invalid_id");
        }
    }
}
