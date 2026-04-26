package com.example.aftersales.entity;

import com.example.aftersales.enums.AfterSaleStatus;
import com.example.aftersales.enums.AfterSaleType;
import com.example.aftersales.enums.ProductStatus;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "after_sales")
public class AfterSale {

    @Id
    @Column(length = 32)
    private String afterSaleNo;

    @Column(nullable = false, length = 32)
    private String orderNo;

    @Column(nullable = false)
    private Long orderItemId;

    @Column(nullable = false)
    private Long productId;

    @Column(length = 128)
    private String productName;

    @Column(nullable = false, length = 32)
    private String userId;

    @Column(length = 64)
    private String userName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AfterSaleType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AfterSaleStatus status;

    @Column(length = 512)
    private String reason;

    @Column(length = 512)
    private String rejectReason;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal applyAmount;

    @Column(precision = 10, scale = 2)
    private BigDecimal approvedAmount;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private ProductStatus productStatus;

    @Column(length = 128)
    private String logisticsCompany;

    @Column(length = 64)
    private String logisticsNo;

    @Column
    private LocalDateTime returnTime;

    @Column
    private LocalDateTime receiveTime;

    @Column
    private LocalDateTime approvedTime;

    @Column
    private LocalDateTime completedTime;

    @Column(nullable = false)
    private LocalDateTime deadline;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    @Column
    private LocalDateTime updateTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
