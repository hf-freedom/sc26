package com.example.aftersales.entity;

import com.example.aftersales.enums.RefundStatus;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "refunds")
public class Refund {

    @Id
    @Column(length = 32)
    private String refundNo;

    @Column(nullable = false, length = 32)
    private String afterSaleNo;

    @Column(nullable = false, length = 32)
    private String orderNo;

    @Column(nullable = false)
    private Long orderItemId;

    @Column(nullable = false, length = 32)
    private String userId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RefundStatus status;

    @Column(length = 512)
    private String failReason;

    @Column
    private Integer retryCount = 0;

    @Column
    private LocalDateTime lastRetryTime;

    @Column
    private LocalDateTime completedTime;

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
