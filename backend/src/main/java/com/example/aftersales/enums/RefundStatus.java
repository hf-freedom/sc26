package com.example.aftersales.enums;

public enum RefundStatus {
    PENDING("待退款"),
    PROCESSING("退款中"),
    SUCCESS("退款成功"),
    FAILED("退款失败");

    private final String description;

    RefundStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
