package com.example.aftersales.enums;

public enum LogisticsStatus {
    PENDING("待发货"),
    SHIPPED("已发货"),
    IN_TRANSIT("运输中"),
    DELIVERED("已签收"),
    RETURNED("已退回");

    private final String description;

    LogisticsStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
