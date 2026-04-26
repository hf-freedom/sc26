package com.example.aftersales.enums;

public enum OrderStatus {
    PENDING_PAYMENT("待付款"),
    PAID("已付款"),
    SHIPPED("已发货"),
    DELIVERED("已收货"),
    COMPLETED("已完成"),
    PARTIALLY_REFUNDED("部分退款"),
    FULLY_REFUNDED("全额退款"),
    CANCELLED("已取消");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
