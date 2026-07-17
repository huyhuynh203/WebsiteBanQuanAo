package com.clothingstore.controller;

import com.clothingstore.dao.UserDAO;
import com.clothingstore.entity.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "ProfileController", urlPatterns = {"/profile", "/profile/update"})
public class ProfileController extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Lấy thông tin mới nhất từ CSDL
        User freshUser = userDAO.getUserById(currentUser.getId());
        session.setAttribute("currentUser", freshUser); // Đồng bộ lại session

        request.getRequestDispatcher("/profile.jsp").forward(request, response);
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
        if ("/profile/update".equals(path)) {
            updateProfile(request, response, currentUser);
        } else {
            response.sendRedirect(request.getContextPath() + "/profile");
        }
    }

    private void updateProfile(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws IOException {
        String fullname = request.getParameter("fullname");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String avatar = request.getParameter("avatar");

        if (fullname == null || fullname.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/profile?error=missing_fullname");
            return;
        }

        currentUser.setFullname(fullname.trim());
        currentUser.setPhone(phone != null ? phone.trim() : "");
        currentUser.setAddress(address != null ? address.trim() : "");
        currentUser.setAvatar(avatar != null ? avatar.trim() : "");

        boolean success = userDAO.updateProfile(currentUser);
        if (success) {
            response.sendRedirect(request.getContextPath() + "/profile?success=update_ok");
        } else {
            response.sendRedirect(request.getContextPath() + "/profile?error=update_failed");
        }
    }
}
