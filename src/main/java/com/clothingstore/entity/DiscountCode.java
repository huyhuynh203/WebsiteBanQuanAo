package com.clothingstore.entity;

import java.sql.Date;
import java.sql.Timestamp;

public class DiscountCode {
    private int id;
    private String code;
    private String description;
    private double discountValue;
    private String discountType; // 'PERCENTAGE', 'FIXED'
    private int maxUses;
    private int usesCount;
    private Date startDate;
    private Date endDate;
    private String status; // 'ACTIVE', 'INACTIVE'
    private Timestamp createdAt;

    public DiscountCode() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(double discountValue) {
        this.discountValue = discountValue;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public int getMaxUses() {
        return maxUses;
    }

    public void setMaxUses(int maxUses) {
        this.maxUses = maxUses;
    }

    public int getUsesCount() {
        return usesCount;
    }

    public void setUsesCount(int usesCount) {
        this.usesCount = usesCount;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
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

    // Kiểm tra xem mã giảm giá có hợp lệ hay không
    public boolean isValid() {
        if (!"ACTIVE".equalsIgnoreCase(status)) {
            return false;
        }
        if (usesCount >= maxUses) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (startDate != null && now < startDate.getTime()) {
            return false;
        }
        if (endDate != null && now > endDate.getTime() + 86400000L) { // Hết ngày hôm đó
            return false;
        }
        return true;
    }

    // Tính số tiền giảm giá dựa vào tổng tiền đơn hàng
    public double calculateDiscount(double totalAmount) {
        if (!isValid()) {
            return 0;
        }
        if ("PERCENTAGE".equalsIgnoreCase(discountType)) {
            return totalAmount * (discountValue / 100.0);
        } else {
            return Math.min(discountValue, totalAmount);
        }
    }
}
