package com.example.aftersales.enums;

public enum AfterSaleStatus {
    PENDING_REVIEW("待审核"),
    APPROVED("审核通过"),
    WAITING_RETURN("待用户寄回"),
    WAITING_RECEIVE("待商家收货"),
    RECEIVED("已收货"),
    REFUNDING("退款中"),
    COMPLETED("已完成"),
    CANCELLED("已取消"),
    REJECTED("已拒绝"),
    TIMEOUT_CLOSED("超时关闭");

    private final String description;

    AfterSaleStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
