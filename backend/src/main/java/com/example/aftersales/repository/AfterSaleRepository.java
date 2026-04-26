package com.example.aftersales.repository;

import com.example.aftersales.entity.AfterSale;
import com.example.aftersales.enums.AfterSaleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AfterSaleRepository extends JpaRepository<AfterSale, String> {

    Optional<AfterSale> findByAfterSaleNo(String afterSaleNo);

    List<AfterSale> findByOrderNo(String orderNo);

    Optional<AfterSale> findByOrderItemId(Long orderItemId);

    List<AfterSale> findByUserId(String userId);

    List<AfterSale> findByStatus(AfterSaleStatus status);

    @Query("SELECT a FROM AfterSale a WHERE a.status = :status AND a.deadline < :now")
    List<AfterSale> findTimeoutAfterSales(@Param("status") AfterSaleStatus status, @Param("now") LocalDateTime now);

    boolean existsByOrderItemId(Long orderItemId);
}
