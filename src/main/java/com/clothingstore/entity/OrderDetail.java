package com.clothingstore.entity;

public class OrderDetail {
    private int id;
    private int orderId;
    private int productDetailId;
    private String productName;
    private String color;
    private String size;
    private double price;
    private int quantity;

    // Trường bổ trợ hiển thị
    private String imageUrl;

    public OrderDetail() {}

    public OrderDetail(int id, int orderId, int productDetailId, String productName, String color, String size, double price, int quantity) {
        this.id = id;
        this.orderId = orderId;
        this.productDetailId = productDetailId;
        this.productName = productName;
        this.color = color;
        this.size = size;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getProductDetailId() {
        return productDetailId;
    }

    public void setProductDetailId(int productDetailId) {
        this.productDetailId = productDetailId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Tính thành tiền từng dòng sản phẩm
    public double getAmount() {
        return price * quantity;
    }
}
