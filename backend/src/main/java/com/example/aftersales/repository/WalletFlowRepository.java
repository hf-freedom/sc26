package com.example.aftersales.repository;

import com.example.aftersales.entity.WalletFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WalletFlowRepository extends JpaRepository<WalletFlow, Long> {

    List<WalletFlow> findByUserIdOrderByCreateTimeDesc(String userId);

    List<WalletFlow> findByOrderNo(String orderNo);

    List<WalletFlow> findByAfterSaleNo(String afterSaleNo);

    List<WalletFlow> findByRefundNo(String refundNo);
}
