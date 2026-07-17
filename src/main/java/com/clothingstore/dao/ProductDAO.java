package com.clothingstore.dao;

import com.clothingstore.entity.Product;
import com.clothingstore.entity.ProductDetail;
import com.clothingstore.entity.ProductImage;
import com.clothingstore.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // Helper map
    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getDouble("price"));
        double dPrice = rs.getDouble("discount_price");
        p.setDiscountPrice(rs.wasNull() ? null : dPrice);
        p.setBrandId(rs.getInt("brand_id"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setNew(rs.getBoolean("is_new"));
        p.setBestSeller(rs.getBoolean("is_best_seller"));
        p.setStatus(rs.getString("status"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));

        try {
            p.setBrandName(rs.getString("brand_name"));
        } catch (SQLException ignored) {}
        try {
            p.setCategoryName(rs.getString("category_name"));
        } catch (SQLException ignored) {}
        try {
            p.setPrimaryImage(rs.getString("primary_image"));
        } catch (SQLException ignored) {}

        return p;
    }

    // Dynamic filtering for customers
    public List<Product> getAll(String search, Integer categoryId, Integer brandId, String color, String size, Double minPrice, Double maxPrice, String sortBy) {
        List<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT DISTINCT p.*, b.name as brand_name, c.name as category_name, " +
            "(SELECT pi.image_url FROM product_images pi WHERE pi.product_id = p.id AND pi.is_primary = 1 LIMIT 1) as primary_image " +
            "FROM products p " +
            "LEFT JOIN brands b ON p.brand_id = b.id " +
            "LEFT JOIN categories c ON p.category_id = c.id " +
            "LEFT JOIN product_details pd ON p.id = pd.product_id " +
            "WHERE p.status = 'ACTIVE' "
        );

        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND p.name LIKE ? ");
            params.add("%" + search.trim() + "%");
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        if (brandId != null && brandId > 0) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }
        if (color != null && !color.trim().isEmpty()) {
            sql.append("AND pd.color = ? ");
            params.add(color.trim());
        }
        if (size != null && !size.trim().isEmpty()) {
            sql.append("AND pd.size = ? ");
            params.add(size.trim());
        }
        if (minPrice != null) {
            sql.append("AND COALESCE(p.discount_price, p.price) >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append("AND COALESCE(p.discount_price, p.price) <= ? ");
            params.add(maxPrice);
        }

        // Sorting
        if ("price_asc".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY COALESCE(p.discount_price, p.price) ASC ");
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY COALESCE(p.discount_price, p.price) DESC ");
        } else if ("newest".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY p.created_at DESC ");
        } else if ("best_seller".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY p.is_best_seller DESC, p.created_at DESC ");
        } else {
            sql.append("ORDER BY p.id DESC ");
        }

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get product details (for detail view)
    public Product getById(int id) {
        String sql = "SELECT p.*, b.name as brand_name, c.name as category_name, " +
                "(SELECT pi.image_url FROM product_images pi WHERE pi.product_id = p.id AND pi.is_primary = 1 LIMIT 1) as primary_image " +
                "FROM products p " +
                "LEFT JOIN brands b ON p.brand_id = b.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product p = mapProduct(rs);
                    p.setImages(getProductImages(id));
                    p.setVariants(getProductVariants(id));
                    return p;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Helper methods to get images and variants
    public List<ProductImage> getProductImages(int productId) {
        List<ProductImage> list = new ArrayList<>();
        String sql = "SELECT * FROM product_images WHERE product_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductImage(
                        rs.getInt("id"),
                        rs.getInt("product_id"),
                        rs.getString("image_url"),
                        rs.getBoolean("is_primary")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<ProductDetail> getProductVariants(int productId) {
        List<ProductDetail> list = new ArrayList<>();
        String sql = "SELECT * FROM product_details WHERE product_id = ? ORDER BY size, color";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductDetail(
                        rs.getInt("id"),
                        rs.getInt("product_id"),
                        rs.getString("color"),
                        rs.getString("size"),
                        rs.getInt("stock")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Promotion lists
    public List<Product> getNewArrivals(int limit) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, b.name as brand_name, c.name as category_name, " +
                "(SELECT pi.image_url FROM product_images pi WHERE pi.product_id = p.id AND pi.is_primary = 1 LIMIT 1) as primary_image " +
                "FROM products p " +
                "LEFT JOIN brands b ON p.brand_id = b.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.status = 'ACTIVE' AND p.is_new = 1 " +
                "ORDER BY p.created_at DESC LIMIT ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> getBestSellers(int limit) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, b.name as brand_name, c.name as category_name, " +
                "(SELECT pi.image_url FROM product_images pi WHERE pi.product_id = p.id AND pi.is_primary = 1 LIMIT 1) as primary_image " +
                "FROM products p " +
                "LEFT JOIN brands b ON p.brand_id = b.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.status = 'ACTIVE' AND p.is_best_seller = 1 " +
                "ORDER BY p.created_at DESC LIMIT ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> getDiscountProducts(int limit) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, b.name as brand_name, c.name as category_name, " +
                "(SELECT pi.image_url FROM product_images pi WHERE pi.product_id = p.id AND pi.is_primary = 1 LIMIT 1) as primary_image " +
                "FROM products p " +
                "LEFT JOIN brands b ON p.brand_id = b.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.status = 'ACTIVE' AND p.discount_price IS NOT NULL AND p.discount_price > 0 " +
                "ORDER BY (p.price - p.discount_price) DESC LIMIT ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Admin CRUD
    public List<Product> getAllForAdmin() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, b.name as brand_name, c.name as category_name, " +
                "(SELECT pi.image_url FROM product_images pi WHERE pi.product_id = p.id AND pi.is_primary = 1 LIMIT 1) as primary_image " +
                "FROM products p " +
                "LEFT JOIN brands b ON p.brand_id = b.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "ORDER BY p.id DESC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int insert(Product p) {
        String sql = "INSERT INTO products (name, description, price, discount_price, brand_id, category_id, is_new, is_best_seller, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setDouble(3, p.getPrice());
            if (p.getDiscountPrice() != null) {
                ps.setDouble(4, p.getDiscountPrice());
            } else {
                ps.setNull(4, java.sql.Types.DECIMAL);
            }
            if (p.getBrandId() > 0) {
                ps.setInt(5, p.getBrandId());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            if (p.getCategoryId() > 0) {
                ps.setInt(6, p.getCategoryId());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }
            ps.setBoolean(7, p.isNew());
            ps.setBoolean(8, p.isBestSeller());
            ps.setString(9, p.getStatus());

            if (ps.executeUpdate() > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean update(Product p) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, discount_price = ?, brand_id = ?, category_id = ?, is_new = ?, is_best_seller = ?, status = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setDouble(3, p.getPrice());
            if (p.getDiscountPrice() != null) {
                ps.setDouble(4, p.getDiscountPrice());
            } else {
                ps.setNull(4, java.sql.Types.DECIMAL);
            }
            if (p.getBrandId() > 0) {
                ps.setInt(5, p.getBrandId());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            if (p.getCategoryId() > 0) {
                ps.setInt(6, p.getCategoryId());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }
            ps.setBoolean(7, p.isNew());
            ps.setBoolean(8, p.isBestSeller());
            ps.setString(9, p.getStatus());
            ps.setInt(10, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Image operations
    public boolean addProductImage(ProductImage image) {
        String sql = "INSERT INTO product_images (product_id, image_url, is_primary) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, image.getProductId());
            ps.setString(2, image.getImageUrl());
            ps.setBoolean(3, image.isPrimary());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean clearProductImages(int productId) {
        String sql = "DELETE FROM product_images WHERE product_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean addProductVariant(ProductDetail detail) {
        String sql = "INSERT INTO product_details (product_id, color, size, stock) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detail.getProductId());
            ps.setString(2, detail.getColor());
            ps.setString(3, detail.getSize());
            ps.setInt(4, detail.getStock());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
