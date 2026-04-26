package com.example.aftersales.enums;

public enum ProductStatus {
    GOOD("完好"),
    DAMAGED("损坏"),
    NEED_REPAIR("需维修");

    private final String description;

    ProductStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
