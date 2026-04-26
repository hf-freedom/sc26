package com.example.aftersales.repository;

import com.example.aftersales.entity.Refund;
import com.example.aftersales.enums.RefundStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefundRepository extends JpaRepository<Refund, String> {

    Optional<Refund> findByRefundNo(String refundNo);

    Optional<Refund> findByAfterSaleNo(String afterSaleNo);

    List<Refund> findByOrderNo(String orderNo);

    List<Refund> findByStatus(RefundStatus status);

    List<Refund> findByStatusAndRetryCountLessThan(RefundStatus status, int maxRetry);

    List<Refund> findByUserId(String userId);
}
