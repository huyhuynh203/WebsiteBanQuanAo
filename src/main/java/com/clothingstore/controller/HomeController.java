package com.clothingstore.controller;

import com.clothingstore.dao.BannerDAO;
import com.clothingstore.dao.BrandDAO;
import com.clothingstore.dao.CategoryDAO;
import com.clothingstore.dao.ProductDAO;
import com.clothingstore.entity.Banner;
import com.clothingstore.entity.Brand;
import com.clothingstore.entity.Category;
import com.clothingstore.entity.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "HomeController", urlPatterns = {"", "/home"})
public class HomeController extends HttpServlet {

    private final BannerDAO bannerDAO = new BannerDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final BrandDAO brandDAO = new BrandDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. Tải danh sách Banner quảng cáo hoạt động
        List<Banner> banners = bannerDAO.getActiveBanners();
        request.setAttribute("banners", banners);

        // 2. Tải danh mục & thương hiệu để hiển thị menu/bộ lọc
        List<Category> categories = categoryDAO.getAll();
        List<Brand> brands = brandDAO.getAll();
        request.getServletContext().setAttribute("categories", categories); // Lưu context dùng chung toàn web
        request.getServletContext().setAttribute("brands", brands);

        // 3. Tải sản phẩm khuyến mãi, mới nhất, bán chạy
        List<Product> newArrivals = productDAO.getNewArrivals(8);
        List<Product> bestSellers = productDAO.getBestSellers(8);
        List<Product> discountProducts = productDAO.getDiscountProducts(8);

        request.setAttribute("newArrivals", newArrivals);
        request.setAttribute("bestSellers", bestSellers);
        request.setAttribute("discountProducts", discountProducts);

        // 4. Chuyển hướng sang trang index.jsp
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
