package com.example.aftersales.service;

import com.example.aftersales.entity.AfterSale;
import com.example.aftersales.entity.Commission;
import com.example.aftersales.entity.CommissionReversal;
import com.example.aftersales.entity.Order;
import com.example.aftersales.repository.CommissionRepository;
import com.example.aftersales.repository.CommissionReversalRepository;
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
public class CommissionService {

    @Autowired
    private CommissionRepository commissionRepository;

    @Autowired
    private CommissionReversalRepository commissionReversalRepository;

    private static final BigDecimal COMMISSION_RATE = new BigDecimal("0.05");

    @Transactional(readOnly = true)
    public List<Commission> getAllCommissions() {
        return commissionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Commission> getCommissionByNo(String commissionNo) {
        return commissionRepository.findByCommissionNo(commissionNo);
    }

    @Transactional(readOnly = true)
    public List<CommissionReversal> getAllCommissionReversals() {
        return commissionReversalRepository.findAll();
    }

    @Transactional
    public Commission createCommission(Order order) {
        if (order.getSalesPersonId() == null) {
            return null;
        }

        Optional<Commission> existing = commissionRepository.findByOrderNo(order.getOrderNo());
        if (existing.isPresent()) {
            return existing.get();
        }

        Commission commission = new Commission();
        commission.setCommissionNo(generateCommissionNo());
        commission.setOrderNo(order.getOrderNo());
        commission.setSalesPersonId(order.getSalesPersonId());
        commission.setSalesPersonName(order.getSalesPersonName());
        commission.setOrderAmount(order.getPaidAmount());
        commission.setCommissionRate(COMMISSION_RATE);
        commission.setCommissionAmount(order.getPaidAmount().multiply(COMMISSION_RATE));
        commission.setSettled(false);

        Commission saved = commissionRepository.save(commission);
        log.info("Commission created: {}", saved.getCommissionNo());
        return saved;
    }

    @Transactional
    public Commission settleCommission(String commissionNo) {
        Commission commission = commissionRepository.findByCommissionNo(commissionNo)
                .orElseThrow(() -> new RuntimeException("Commission not found"));

        if (commission.getSettled()) {
            throw new RuntimeException("Commission already settled");
        }

        commission.setSettled(true);
        commission.setSettledTime(LocalDateTime.now());

        Commission saved = commissionRepository.save(commission);
        log.info("Commission settled: {}", commissionNo);
        return saved;
    }

    @Transactional
    public CommissionReversal createCommissionReversal(AfterSale afterSale, Order order) {
        Optional<Commission> commissionOpt = commissionRepository.findByOrderNoAndSettledTrue(order.getOrderNo());
        if (!commissionOpt.isPresent()) {
            log.warn("No settled commission found for order: {}", order.getOrderNo());
            return null;
        }

        Commission commission = commissionOpt.get();

        Optional<CommissionReversal> existing = commissionReversalRepository.findByAfterSaleNo(afterSale.getAfterSaleNo());
        if (existing.isPresent()) {
            return existing.get();
        }

        BigDecimal refundRate = afterSale.getApprovedAmount().divide(order.getPaidAmount(), 4, BigDecimal.ROUND_HALF_UP);
        BigDecimal reversalAmount = commission.getCommissionAmount().multiply(refundRate);

        CommissionReversal reversal = new CommissionReversal();
        reversal.setReversalNo(generateReversalNo());
        reversal.setCommissionNo(commission.getCommissionNo());
        reversal.setAfterSaleNo(afterSale.getAfterSaleNo());
        reversal.setOrderNo(order.getOrderNo());
        reversal.setSalesPersonId(order.getSalesPersonId());
        reversal.setSalesPersonName(order.getSalesPersonName());
        reversal.setOriginalCommission(commission.getCommissionAmount());
        reversal.setReversalAmount(reversalAmount);
        reversal.setReason("Customer refund: " + afterSale.getAfterSaleNo());
        reversal.setProcessed(false);

        CommissionReversal saved = commissionReversalRepository.save(reversal);

        commission.setReversed(true);
        commissionRepository.save(commission);

        log.info("Commission reversal created: {}", saved.getReversalNo());
        return saved;
    }

    @Transactional
    public void processPendingReversals() {
        List<CommissionReversal> pending = commissionReversalRepository.findByProcessedFalse();

        for (CommissionReversal reversal : pending) {
            reversal.setProcessed(true);
            reversal.setProcessedTime(LocalDateTime.now());
            commissionReversalRepository.save(reversal);
            log.info("Commission reversal processed: {}", reversal.getReversalNo());
        }
    }

    private String generateCommissionNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return "CM" + timestamp + random;
    }

    private String generateReversalNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return "CR" + timestamp + random;
    }
}
