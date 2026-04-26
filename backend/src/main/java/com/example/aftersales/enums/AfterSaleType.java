package com.example.aftersales.enums;

public enum AfterSaleType {
    RETURN_REFUND("退货退款"),
    REFUND_ONLY("仅退款");

    private final String description;

    AfterSaleType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
