package com.example.aftersales.entity;

import com.example.aftersales.enums.LogisticsStatus;
import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "reverse_logistics")
public class ReverseLogistics {

    @Id
    @Column(length = 32)
    private String logisticsNo;

    @Column(nullable = false, length = 32)
    private String afterSaleNo;

    @Column(nullable = false, length = 32)
    private String orderNo;

    @Column(nullable = false)
    private Long orderItemId;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false, length = 32)
    private String userId;

    @Column(length = 128)
    private String logisticsCompany;

    @Column(length = 64)
    private String trackingNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LogisticsStatus status;

    @Column(length = 512)
    private String senderAddress;

    @Column(length = 512)
    private String receiverAddress;

    @Column
    private LocalDateTime shippedTime;

    @Column
    private LocalDateTime deliveredTime;

    @Column(length = 512)
    private String remark;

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
