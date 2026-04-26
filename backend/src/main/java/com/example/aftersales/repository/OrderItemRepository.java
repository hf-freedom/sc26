package com.example.aftersales.repository;

import com.example.aftersales.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderOrderNo(String orderNo);

    Optional<OrderItem> findByIdAndOrderOrderNo(Long id, String orderNo);

    boolean existsByIdAndHasAfterSale(Long id, boolean hasAfterSale);

    List<OrderItem> findByAfterSaleNo(String afterSaleNo);
}
