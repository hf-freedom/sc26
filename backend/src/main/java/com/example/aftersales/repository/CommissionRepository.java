package com.example.aftersales.repository;

import com.example.aftersales.entity.Commission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommissionRepository extends JpaRepository<Commission, String> {

    Optional<Commission> findByCommissionNo(String commissionNo);

    Optional<Commission> findByOrderNo(String orderNo);

    List<Commission> findBySalesPersonId(String salesPersonId);

    List<Commission> findBySettledTrue();

    Optional<Commission> findByOrderNoAndSettledTrue(String orderNo);
}
