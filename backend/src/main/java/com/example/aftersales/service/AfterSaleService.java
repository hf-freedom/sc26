package com.example.aftersales.service;

import com.example.aftersales.entity.*;
import com.example.aftersales.enums.*;
import com.example.aftersales.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Service
public class AfterSaleService {

    @Autowired
    private AfterSaleRepository afterSaleRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private ReverseLogisticsService reverseLogisticsService;

    @Autowired
    private RefundService refundService;

    @Transactional(readOnly = true)
    public List<AfterSale> getAllAfterSales() {
        return afterSaleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<AfterSale> getAfterSaleByNo(String afterSaleNo) {
        return afterSaleRepository.findByAfterSaleNo(afterSaleNo);
    }

    @Transactional(readOnly = true)
    public List<AfterSale> getAfterSalesByOrderNo(String orderNo) {
        return afterSaleRepository.findByOrderNo(orderNo);
    }

    @Transactional
    public AfterSale applyAfterSale(String orderNo, Long orderItemId, AfterSaleType type, BigDecimal applyAmount, String reason) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderItem item = orderItemRepository.findByIdAndOrderOrderNo(orderItemId, orderNo)
                .orElseThrow(() -> new RuntimeException("Order item not found"));

        if (item.getHasAfterSale()) {
            throw new RuntimeException("This item has already applied for after-sale");
        }

        if (type == AfterSaleType.RETURN_REFUND) {
            if (order.getStatus() != OrderStatus.SHIPPED && 
                order.getStatus() != OrderStatus.DELIVERED && 
                order.getStatus() != OrderStatus.COMPLETED) {
                throw new RuntimeException("Return-refund is only available for shipped/delivered orders");
            }
        }

        if (type == AfterSaleType.REFUND_ONLY) {
            if (order.getStatus() == OrderStatus.SHIPPED || 
                order.getStatus() == OrderStatus.DELIVERED || 
                order.getStatus() == OrderStatus.COMPLETED) {
                throw new RuntimeException("Refund-only is not available for shipped orders, please use return-refund");
            }
        }

        if (applyAmount.compareTo(item.getPaidAmount()) > 0) {
            throw new RuntimeException("Refund amount cannot exceed paid amount");
        }

        AfterSale afterSale = new AfterSale();
        afterSale.setAfterSaleNo(generateAfterSaleNo());
        afterSale.setOrderNo(orderNo);
        afterSale.setOrderItemId(orderItemId);
        afterSale.setProductId(item.getProductId());
        afterSale.setProductName(item.getProductName());
        afterSale.setUserId(order.getUserId());
        afterSale.setUserName(order.getUserName());
        afterSale.setType(type);
        afterSale.setStatus(AfterSaleStatus.PENDING_REVIEW);
        afterSale.setReason(reason);
        afterSale.setApplyAmount(applyAmount);
        afterSale.setDeadline(LocalDateTime.now().plusDays(7));

        AfterSale saved = afterSaleRepository.save(afterSale);

        item.setHasAfterSale(true);
        item.setAfterSaleNo(saved.getAfterSaleNo());
        orderItemRepository.save(item);

        log.info("After-sale applied: {}", saved.getAfterSaleNo());
        return saved;
    }

    @Transactional
    public AfterSale approveAfterSale(String afterSaleNo, BigDecimal approvedAmount) {
        AfterSale afterSale = afterSaleRepository.findByAfterSaleNo(afterSaleNo)
                .orElseThrow(() -> new RuntimeException("After-sale not found"));

        if (afterSale.getStatus() != AfterSaleStatus.PENDING_REVIEW) {
            throw new RuntimeException("After-sale is not pending review");
        }

        OrderItem item = orderItemRepository.findById(afterSale.getOrderItemId())
                .orElseThrow(() -> new RuntimeException("Order item not found"));

        if (approvedAmount.compareTo(item.getPaidAmount()) > 0) {
            throw new RuntimeException("Approved amount cannot exceed paid amount");
        }

        afterSale.setStatus(AfterSaleStatus.APPROVED);
        afterSale.setApprovedAmount(approvedAmount);
        afterSale.setApprovedTime(LocalDateTime.now());

        if (afterSale.getType() == AfterSaleType.RETURN_REFUND) {
            afterSale.setStatus(AfterSaleStatus.WAITING_RETURN);
            reverseLogisticsService.createReverseLogistics(afterSale);
        }

        AfterSale saved = afterSaleRepository.save(afterSale);
        log.info("After-sale approved: {}", afterSaleNo);
        return saved;
    }

    @Transactional
    public AfterSale rejectAfterSale(String afterSaleNo, String rejectReason) {
        AfterSale afterSale = afterSaleRepository.findByAfterSaleNo(afterSaleNo)
                .orElseThrow(() -> new RuntimeException("After-sale not found"));

        if (afterSale.getStatus() != AfterSaleStatus.PENDING_REVIEW) {
            throw new RuntimeException("After-sale is not pending review");
        }

        afterSale.setStatus(AfterSaleStatus.REJECTED);
        afterSale.setRejectReason(rejectReason);

        OrderItem item = orderItemRepository.findById(afterSale.getOrderItemId())
                .orElseThrow(() -> new RuntimeException("Order item not found"));
        item.setHasAfterSale(false);
        item.setAfterSaleNo(null);
        orderItemRepository.save(item);

        AfterSale saved = afterSaleRepository.save(afterSale);
        log.info("After-sale rejected: {}", afterSaleNo);
        return saved;
    }

    @Transactional
    public AfterSale userReturn(String afterSaleNo, String logisticsCompany, String logisticsNo) {
        AfterSale afterSale = afterSaleRepository.findByAfterSaleNo(afterSaleNo)
                .orElseThrow(() -> new RuntimeException("After-sale not found"));

        if (afterSale.getStatus() != AfterSaleStatus.WAITING_RETURN) {
            throw new RuntimeException("After-sale is not waiting for return");
        }

        afterSale.setStatus(AfterSaleStatus.WAITING_RECEIVE);
        afterSale.setLogisticsCompany(logisticsCompany);
        afterSale.setLogisticsNo(logisticsNo);
        afterSale.setReturnTime(LocalDateTime.now());

        reverseLogisticsService.updateLogisticsShipped(afterSaleNo, logisticsCompany, logisticsNo);

        AfterSale saved = afterSaleRepository.save(afterSale);
        log.info("User returned: {}", afterSaleNo);
        return saved;
    }

    @Transactional
    public AfterSale merchantReceive(String afterSaleNo, ProductStatus productStatus) {
        AfterSale afterSale = afterSaleRepository.findByAfterSaleNo(afterSaleNo)
                .orElseThrow(() -> new RuntimeException("After-sale not found"));

        if (afterSale.getStatus() != AfterSaleStatus.WAITING_RECEIVE) {
            throw new RuntimeException("After-sale is not waiting for receive");
        }

        afterSale.setStatus(AfterSaleStatus.RECEIVED);
        afterSale.setProductStatus(productStatus);
        afterSale.setReceiveTime(LocalDateTime.now());

        reverseLogisticsService.updateLogisticsDelivered(afterSaleNo);

        OrderItem item = orderItemRepository.findById(afterSale.getOrderItemId())
                .orElseThrow(() -> new RuntimeException("Order item not found"));

        if (productStatus == ProductStatus.GOOD) {
            productService.addStock(item.getProductId(), 1);
        }

        AfterSale saved = afterSaleRepository.save(afterSale);
        log.info("Merchant received: {}", afterSaleNo);
        return saved;
    }

    @Transactional
    public List<AfterSale> closeTimeoutAfterSales() {
        LocalDateTime now = LocalDateTime.now();
        List<AfterSale> timeoutList = afterSaleRepository.findTimeoutAfterSales(
                AfterSaleStatus.WAITING_RETURN, now);

        for (AfterSale afterSale : timeoutList) {
            afterSale.setStatus(AfterSaleStatus.TIMEOUT_CLOSED);
            afterSaleRepository.save(afterSale);

            OrderItem item = orderItemRepository.findById(afterSale.getOrderItemId())
                    .orElseThrow(() -> new RuntimeException("Order item not found"));
            item.setHasAfterSale(false);
            item.setAfterSaleNo(null);
            orderItemRepository.save(item);

            log.info("After-sale timeout closed: {}", afterSale.getAfterSaleNo());
        }

        return timeoutList;
    }

    private String generateAfterSaleNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return "AS" + timestamp + random;
    }
}
