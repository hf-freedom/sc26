package com.example.aftersales.entity;

import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "wallet_flows")
public class WalletFlow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String userId;

    @Column(nullable = false, length = 64)
    private String flowType;

    @Column(nullable = false, length = 64)
    private String direction;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal balance;

    @Column(length = 32)
    private String orderNo;

    @Column(length = 32)
    private String afterSaleNo;

    @Column(length = 32)
    private String refundNo;

    @Column(length = 512)
    private String remark;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
