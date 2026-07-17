package com.clothingstore.controller;

import com.clothingstore.dao.ReviewDAO;
import com.clothingstore.entity.Review;
import com.clothingstore.entity.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "ReviewController", urlPatterns = {"/review/add"})
public class ReviewController extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            int rating = Integer.parseInt(request.getParameter("rating"));
            String comment = request.getParameter("comment");

            if (comment == null || comment.trim().isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/product-detail?id=" + productId + "&error=empty_comment");
                return;
            }

            Review review = new Review();
            review.setUserId(currentUser.getId());
            review.setProductId(productId);
            review.setRating(rating);
            review.setComment(comment.trim());

            boolean success = reviewDAO.addReview(review);
            if (success) {
                response.sendRedirect(request.getContextPath() + "/product-detail?id=" + productId + "&success=review_added");
            } else {
                response.sendRedirect(request.getContextPath() + "/product-detail?id=" + productId + "&error=review_failed");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/products");
        }
    }
}
