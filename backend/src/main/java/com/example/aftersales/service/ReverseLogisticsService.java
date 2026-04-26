package com.example.aftersales.service;

import com.example.aftersales.entity.AfterSale;
import com.example.aftersales.entity.Order;
import com.example.aftersales.entity.OrderItem;
import com.example.aftersales.entity.ReverseLogistics;
import com.example.aftersales.enums.LogisticsStatus;
import com.example.aftersales.repository.OrderItemRepository;
import com.example.aftersales.repository.OrderRepository;
import com.example.aftersales.repository.ReverseLogisticsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Service
public class ReverseLogisticsService {

    @Autowired
    private ReverseLogisticsRepository reverseLogisticsRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Transactional(readOnly = true)
    public List<ReverseLogistics> getAllLogistics() {
        return reverseLogisticsRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<ReverseLogistics> getLogisticsByNo(String logisticsNo) {
        return reverseLogisticsRepository.findByLogisticsNo(logisticsNo);
    }

    @Transactional(readOnly = true)
    public Optional<ReverseLogistics> getLogisticsByAfterSaleNo(String afterSaleNo) {
        return reverseLogisticsRepository.findByAfterSaleNo(afterSaleNo);
    }

    @Transactional
    public ReverseLogistics createReverseLogistics(AfterSale afterSale) {
        Order order = orderRepository.findByOrderNo(afterSale.getOrderNo())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderItem item = orderItemRepository.findById(afterSale.getOrderItemId())
                .orElseThrow(() -> new RuntimeException("Order item not found"));

        ReverseLogistics logistics = new ReverseLogistics();
        logistics.setLogisticsNo(generateLogisticsNo());
        logistics.setAfterSaleNo(afterSale.getAfterSaleNo());
        logistics.setOrderNo(afterSale.getOrderNo());
        logistics.setOrderItemId(afterSale.getOrderItemId());
        logistics.setProductId(afterSale.getProductId());
        logistics.setUserId(afterSale.getUserId());
        logistics.setStatus(LogisticsStatus.PENDING);

        ReverseLogistics saved = reverseLogisticsRepository.save(logistics);
        log.info("Reverse logistics created: {}", saved.getLogisticsNo());
        return saved;
    }

    @Transactional
    public ReverseLogistics updateLogisticsShipped(String afterSaleNo, String logisticsCompany, String trackingNo) {
        ReverseLogistics logistics = reverseLogisticsRepository.findByAfterSaleNo(afterSaleNo)
                .orElseThrow(() -> new RuntimeException("Logistics not found"));

        logistics.setStatus(LogisticsStatus.SHIPPED);
        logistics.setLogisticsCompany(logisticsCompany);
        logistics.setTrackingNo(trackingNo);
        logistics.setShippedTime(LocalDateTime.now());

        ReverseLogistics saved = reverseLogisticsRepository.save(logistics);
        log.info("Logistics updated to shipped: {}", logistics.getLogisticsNo());
        return saved;
    }

    @Transactional
    public ReverseLogistics updateLogisticsDelivered(String afterSaleNo) {
        ReverseLogistics logistics = reverseLogisticsRepository.findByAfterSaleNo(afterSaleNo)
                .orElseThrow(() -> new RuntimeException("Logistics not found"));

        logistics.setStatus(LogisticsStatus.DELIVERED);
        logistics.setDeliveredTime(LocalDateTime.now());

        ReverseLogistics saved = reverseLogisticsRepository.save(logistics);
        log.info("Logistics updated to delivered: {}", logistics.getLogisticsNo());
        return saved;
    }

    private String generateLogisticsNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return "RL" + timestamp + random;
    }
}
