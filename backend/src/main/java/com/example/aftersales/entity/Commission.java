package com.example.aftersales.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "commissions")
public class Commission {

    @Id
    @Column(length = 32)
    private String commissionNo;

    @Column(nullable = false, length = 32)
    private String orderNo;

    @Column(nullable = false, length = 32)
    private String salesPersonId;

    @Column(length = 64)
    private String salesPersonName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal orderAmount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal commissionRate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal commissionAmount;

    @Column(nullable = false)
    private Boolean settled = false;

    @Column
    private Boolean reversed = false;

    @Column
    private LocalDateTime settledTime;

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
