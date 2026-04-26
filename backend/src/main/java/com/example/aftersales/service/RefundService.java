package com.example.aftersales.service;

import com.example.aftersales.entity.*;
import com.example.aftersales.enums.AfterSaleStatus;
import com.example.aftersales.enums.AfterSaleType;
import com.example.aftersales.enums.RefundStatus;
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
public class RefundService {

    @Autowired
    private RefundRepository refundRepository;

    @Autowired
    private AfterSaleRepository afterSaleRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CommissionService commissionService;

    @Autowired
    private WalletFlowService walletFlowService;

    @Autowired
    private SalesReportService salesReportService;

    @Transactional(readOnly = true)
    public List<Refund> getAllRefunds() {
        return refundRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Refund> getRefundByNo(String refundNo) {
        return refundRepository.findByRefundNo(refundNo);
    }

    @Transactional(readOnly = true)
    public List<Refund> getFailedRefunds() {
        return refundRepository.findByStatusAndRetryCountLessThan(RefundStatus.FAILED, 5);
    }

    @Transactional
    public Refund createRefund(AfterSale afterSale) {
        Refund refund = new Refund();
        refund.setRefundNo(generateRefundNo());
        refund.setAfterSaleNo(afterSale.getAfterSaleNo());
        refund.setOrderNo(afterSale.getOrderNo());
        refund.setOrderItemId(afterSale.getOrderItemId());
        refund.setUserId(afterSale.getUserId());
        refund.setAmount(afterSale.getApprovedAmount());
        refund.setStatus(RefundStatus.PENDING);

        Refund saved = refundRepository.save(refund);
        log.info("Refund created: {}", saved.getRefundNo());
        return saved;
    }

    @Transactional
    public Refund processRefund(String afterSaleNo) {
        AfterSale afterSale = afterSaleRepository.findByAfterSaleNo(afterSaleNo)
                .orElseThrow(() -> new RuntimeException("After-sale not found"));

        if (afterSale.getType() == AfterSaleType.RETURN_REFUND) {
            if (afterSale.getStatus() != AfterSaleStatus.RECEIVED) {
                throw new RuntimeException("Refund can only be processed after merchant received the product");
            }
        } else {
            if (afterSale.getStatus() != AfterSaleStatus.APPROVED) {
                throw new RuntimeException("Refund can only be processed after approval");
            }
        }

        Refund refund = refundRepository.findByAfterSaleNo(afterSaleNo)
                .orElseGet(() -> createRefund(afterSale));

        if (refund.getStatus() == RefundStatus.SUCCESS) {
            throw new RuntimeException("Refund already processed");
        }

        refund.setStatus(RefundStatus.PROCESSING);
        refundRepository.save(refund);

        afterSale.setStatus(AfterSaleStatus.REFUNDING);
        afterSaleRepository.save(afterSale);

        boolean refundSuccess = executeRefund(refund);

        if (refundSuccess) {
            return completeRefund(refund, afterSale);
        } else {
            refund.setStatus(RefundStatus.FAILED);
            refund.setFailReason("Payment gateway error - simulated failure");
            refundRepository.save(refund);

            afterSale.setStatus(AfterSaleStatus.RECEIVED);
            afterSaleRepository.save(afterSale);

            log.error("Refund failed: {}", refund.getRefundNo());
            return refund;
        }
    }

    private boolean executeRefund(Refund refund) {
        Random random = new Random();
        return random.nextDouble() > 0.1;
    }

    @Transactional
    public Refund completeRefund(Refund refund, AfterSale afterSale) {
        refund.setStatus(RefundStatus.SUCCESS);
        refund.setCompletedTime(LocalDateTime.now());
        Refund savedRefund = refundRepository.save(refund);

        afterSale.setStatus(AfterSaleStatus.COMPLETED);
        afterSale.setCompletedTime(LocalDateTime.now());
        afterSaleRepository.save(afterSale);

        OrderItem item = orderItemRepository.findById(afterSale.getOrderItemId())
                .orElseThrow(() -> new RuntimeException("Order item not found"));
        item.setRefundedAmount(item.getRefundedAmount().add(afterSale.getApprovedAmount()));
        orderItemRepository.save(item);

        Order order = orderRepository.findByOrderNo(afterSale.getOrderNo())
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setRefundedAmount(order.getRefundedAmount().add(afterSale.getApprovedAmount()));
        orderRepository.save(order);

        updateOrderStatusAfterRefund(order.getOrderNo());
        walletFlowService.recordRefundFlow(refund);
        salesReportService.updateReportForRefund(afterSale.getApprovedAmount());

        if (order.getCommissionSettled()) {
            commissionService.createCommissionReversal(afterSale, order);
        }

        log.info("Refund completed: {}", refund.getRefundNo());
        return savedRefund;
    }

    @Transactional
    public void retryFailedRefunds() {
        List<Refund> failedRefunds = refundRepository.findByStatusAndRetryCountLessThan(RefundStatus.FAILED, 5);

        for (Refund refund : failedRefunds) {
            AfterSale afterSale = afterSaleRepository.findByAfterSaleNo(refund.getAfterSaleNo())
                    .orElse(null);
            
            if (afterSale == null) {
                continue;
            }

            refund.setRetryCount(refund.getRetryCount() + 1);
            refund.setLastRetryTime(LocalDateTime.now());

            boolean success = executeRefund(refund);

            if (success) {
                completeRefund(refund, afterSale);
                log.info("Refund retry succeeded: {}", refund.getRefundNo());
            } else {
                refundRepository.save(refund);
                log.warn("Refund retry failed: {}, retry count: {}", refund.getRefundNo(), refund.getRetryCount());
            }
        }
    }

    private void updateOrderStatusAfterRefund(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        List<OrderItem> items = orderItemRepository.findByOrderOrderNo(orderNo);

        boolean allRefunded = true;
        boolean partiallyRefunded = false;

        for (OrderItem item : items) {
            if (item.getRefundedAmount().compareTo(BigDecimal.ZERO) > 0) {
                partiallyRefunded = true;
            }
            if (item.getRefundedAmount().compareTo(item.getPaidAmount()) < 0) {
                allRefunded = false;
            }
        }

        if (allRefunded) {
            order.setStatus(com.example.aftersales.enums.OrderStatus.FULLY_REFUNDED);
        } else if (partiallyRefunded) {
            order.setStatus(com.example.aftersales.enums.OrderStatus.PARTIALLY_REFUNDED);
        }

        orderRepository.save(order);
    }

    private String generateRefundNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return "RF" + timestamp + random;
    }
}
