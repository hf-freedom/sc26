package com.example.aftersales.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "commission_reversals")
public class CommissionReversal {

    @Id
    @Column(length = 32)
    private String reversalNo;

    @Column(nullable = false, length = 32)
    private String commissionNo;

    @Column(nullable = false, length = 32)
    private String afterSaleNo;

    @Column(nullable = false, length = 32)
    private String orderNo;

    @Column(nullable = false, length = 32)
    private String salesPersonId;

    @Column(length = 64)
    private String salesPersonName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal originalCommission;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal reversalAmount;

    @Column(length = 512)
    private String reason;

    @Column(nullable = false)
    private Boolean processed = false;

    @Column
    private LocalDateTime processedTime;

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
