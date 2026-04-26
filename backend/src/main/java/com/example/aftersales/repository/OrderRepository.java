package com.example.aftersales.repository;

import com.example.aftersales.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

    Optional<Order> findByOrderNo(String orderNo);

    List<Order> findByUserId(String userId);

    List<Order> findBySalesPersonId(String salesPersonId);

    boolean existsByOrderNo(String orderNo);
}
