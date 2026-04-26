package com.example.aftersales.repository;

import com.example.aftersales.entity.CommissionReversal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommissionReversalRepository extends JpaRepository<CommissionReversal, String> {

    Optional<CommissionReversal> findByReversalNo(String reversalNo);

    List<CommissionReversal> findByCommissionNo(String commissionNo);

    Optional<CommissionReversal> findByAfterSaleNo(String afterSaleNo);

    List<CommissionReversal> findByOrderNo(String orderNo);

    List<CommissionReversal> findBySalesPersonId(String salesPersonId);

    List<CommissionReversal> findByProcessedFalse();
}
