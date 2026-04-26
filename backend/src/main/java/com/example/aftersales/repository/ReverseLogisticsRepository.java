package com.example.aftersales.repository;

import com.example.aftersales.entity.ReverseLogistics;
import com.example.aftersales.enums.LogisticsStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReverseLogisticsRepository extends JpaRepository<ReverseLogistics, String> {

    Optional<ReverseLogistics> findByLogisticsNo(String logisticsNo);

    Optional<ReverseLogistics> findByAfterSaleNo(String afterSaleNo);

    List<ReverseLogistics> findByOrderNo(String orderNo);

    List<ReverseLogistics> findByStatus(LogisticsStatus status);

    List<ReverseLogistics> findByUserId(String userId);
}
