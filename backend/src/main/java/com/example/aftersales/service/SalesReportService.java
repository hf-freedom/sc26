package com.example.aftersales.service;

import com.example.aftersales.entity.SalesReport;
import com.example.aftersales.repository.SalesReportRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class SalesReportService {

    @Autowired
    private SalesReportRepository salesReportRepository;

    @Transactional(readOnly = true)
    public List<SalesReport> getAllReports() {
        return salesReportRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<SalesReport> getTodayReport() {
        return salesReportRepository.findByReportDate(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<SalesReport> getReportsBetween(LocalDate start, LocalDate end) {
        return salesReportRepository.findByReportDateBetweenOrderByReportDateDesc(start, end);
    }

    @Transactional
    public SalesReport getOrCreateTodayReport() {
        LocalDate today = LocalDate.now();
        return salesReportRepository.findByReportDate(today)
                .orElseGet(() -> {
                    SalesReport report = new SalesReport();
                    report.setReportDate(today);
                    return salesReportRepository.save(report);
                });
    }

    @Transactional
    public void updateReportForSale(BigDecimal salesAmount, BigDecimal discountAmount) {
        SalesReport report = getOrCreateTodayReport();
        report.setOrderCount(report.getOrderCount() + 1);
        report.setTotalSales(report.getTotalSales().add(salesAmount));
        report.setTotalDiscount(report.getTotalDiscount().add(discountAmount));
        report.setNetSales(report.getNetSales().add(salesAmount.subtract(discountAmount)));
        salesReportRepository.save(report);
        log.info("Sales report updated for sale");
    }

    @Transactional
    public void updateReportForRefund(BigDecimal refundAmount) {
        SalesReport report = getOrCreateTodayReport();
        report.setRefundCount(report.getRefundCount() + 1);
        report.setRefundAmount(report.getRefundAmount().add(refundAmount));
        report.setNetSales(report.getNetSales().subtract(refundAmount));
        salesReportRepository.save(report);
        log.info("Sales report updated for refund, amount: {}", refundAmount);
    }

    @Transactional
    public void updateReportForCommission(BigDecimal commissionAmount) {
        SalesReport report = getOrCreateTodayReport();
        report.setCommissionAmount(report.getCommissionAmount().add(commissionAmount));
        salesReportRepository.save(report);
        log.info("Sales report updated for commission, amount: {}", commissionAmount);
    }
}
