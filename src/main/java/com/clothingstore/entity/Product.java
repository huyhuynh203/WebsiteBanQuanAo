package com.clothingstore.entity;

import java.sql.Timestamp;
import java.util.List;

public class Product {
    private int id;
    private String name;
    private String description;
    private double price;
    private Double discountPrice; // Có thể null
    private int brandId;
    private int categoryId;
    private boolean isNew;
    private boolean isBestSeller;
    private String status; // 'ACTIVE', 'INACTIVE'
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Các trường bổ trợ (để hiển thị phía giao diện dễ dàng hơn)
    private String brandName;
    private String categoryName;
    private String primaryImage;
    private List<ProductImage> images;
    private List<ProductDetail> variants;

    public Product() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Double getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(Double discountPrice) {
        this.discountPrice = discountPrice;
    }

    public int getBrandId() {
        return brandId;
    }

    public void setBrandId(int brandId) {
        this.brandId = brandId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public boolean isNew() {
        return isNew;
    }

    public boolean getIsNew() {
        return isNew;
    }

    public void setNew(boolean isNew) {
        this.isNew = isNew;
    }

    public boolean isBestSeller() {
        return isBestSeller;
    }

    public boolean getIsBestSeller() {
        return isBestSeller;
    }

    public void setBestSeller(boolean isBestSeller) {
        this.isBestSeller = isBestSeller;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getPrimaryImage() {
        return primaryImage;
    }

    public void setPrimaryImage(String primaryImage) {
        this.primaryImage = primaryImage;
    }

    public List<ProductImage> getImages() {
        return images;
    }

    public void setImages(List<ProductImage> images) {
        this.images = images;
    }

    public List<ProductDetail> getVariants() {
        return variants;
    }

    public void setVariants(List<ProductDetail> variants) {
        this.variants = variants;
    }

    // Tiện ích lấy giá bán thực tế (nếu có giảm giá thì lấy giá giảm, không thì giá gốc)
    public double getActualPrice() {
        return (discountPrice != null && discountPrice > 0) ? discountPrice : price;
    }
}
