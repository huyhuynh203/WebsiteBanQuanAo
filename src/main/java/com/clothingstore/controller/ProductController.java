package com.clothingstore.controller;

import com.clothingstore.dao.BrandDAO;
import com.clothingstore.dao.CategoryDAO;
import com.clothingstore.dao.ProductDAO;
import com.clothingstore.dao.ProductDetailDAO;
import com.clothingstore.dao.ReviewDAO;
import com.clothingstore.entity.Brand;
import com.clothingstore.entity.Category;
import com.clothingstore.entity.Product;
import com.clothingstore.entity.Review;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "ProductController", urlPatterns = {"/products", "/product-detail"})
public class ProductController extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ProductDetailDAO productDetailDAO = new ProductDetailDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final BrandDAO brandDAO = new BrandDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        
        if ("/product-detail".equals(path)) {
            showDetail(request, response);
        } else {
            showList(request, response);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Lấy các tham số lọc từ request
        String search = request.getParameter("q");
        
        String catIdParam = request.getParameter("categoryId");
        Integer categoryId = (catIdParam != null && !catIdParam.isEmpty()) ? Integer.parseInt(catIdParam) : null;
        
        String brandIdParam = request.getParameter("brandId");
        Integer brandId = (brandIdParam != null && !brandIdParam.isEmpty()) ? Integer.parseInt(brandIdParam) : null;
        
        String color = request.getParameter("color");
        String size = request.getParameter("size");
        
        String minPriceParam = request.getParameter("minPrice");
        Double minPrice = (minPriceParam != null && !minPriceParam.isEmpty()) ? Double.parseDouble(minPriceParam) : null;
        
        String maxPriceParam = request.getParameter("maxPrice");
        Double maxPrice = (maxPriceParam != null && !maxPriceParam.isEmpty()) ? Double.parseDouble(maxPriceParam) : null;
        
        String sortBy = request.getParameter("sortBy");

        // Tìm kiếm và lấy danh sách sản phẩm
        List<Product> products = productDAO.getAll(search, categoryId, brandId, color, size, minPrice, maxPrice, sortBy);
        
        // Tải các bộ lọc cho sidebar (Toàn bộ màu, size, danh mục, thương hiệu có sẵn)
        List<String> colors = productDetailDAO.getAllColors();
        List<String> sizes = productDetailDAO.getAllSizes();
        List<Category> categories = categoryDAO.getAll();
        List<Brand> brands = brandDAO.getAll();

        request.setAttribute("products", products);
        request.setAttribute("colorsList", colors);
        request.setAttribute("sizesList", sizes);
        request.setAttribute("categoriesList", categories);
        request.setAttribute("brandsList", brands);
        
        // Giữ lại các giá trị lọc để hiển thị trên UI
        request.setAttribute("selectedSearch", search);
        request.setAttribute("selectedCategory", categoryId);
        request.setAttribute("selectedBrand", brandId);
        request.setAttribute("selectedColor", color);
        request.setAttribute("selectedSize", size);
        request.setAttribute("selectedMinPrice", minPriceParam);
        request.setAttribute("selectedMaxPrice", maxPriceParam);
        request.setAttribute("selectedSortBy", sortBy);

        request.getRequestDispatcher("/products.jsp").forward(request, response);
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        try {
            int productId = Integer.parseInt(idParam);
            Product product = productDAO.getById(productId);
            
            if (product == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy sản phẩm");
                return;
            }

            // Tải danh sách đánh giá của sản phẩm
            List<Review> reviews = reviewDAO.getByProductId(productId);
            
            // Tính sao trung bình
            double avgRating = 0;
            if (!reviews.isEmpty()) {
                double sum = 0;
                for (Review r : reviews) {
                    sum += r.getRating();
                }
                avgRating = sum / reviews.size();
            }

            request.setAttribute("product", product);
            request.setAttribute("reviews", reviews);
            request.setAttribute("avgRating", avgRating);

            request.getRequestDispatcher("/product-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/products");
        }
    }
}
