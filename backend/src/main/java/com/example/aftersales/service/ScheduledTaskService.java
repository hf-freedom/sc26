package com.example.aftersales.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ScheduledTaskService {

    @Autowired
    private AfterSaleService afterSaleService;

    @Autowired
    private RefundService refundService;

    @Scheduled(fixedRate = 60000)
    public void scanTimeoutAfterSales() {
        log.info("Starting scheduled task: scan timeout after-sales");
        try {
            afterSaleService.closeTimeoutAfterSales();
            log.info("Scheduled task completed: scan timeout after-sales");
        } catch (Exception e) {
            log.error("Error in scan timeout after-sales task", e);
        }
    }

    @Scheduled(fixedRate = 120000)
    public void scanFailedRefunds() {
        log.info("Starting scheduled task: scan failed refunds");
        try {
            refundService.retryFailedRefunds();
            log.info("Scheduled task completed: scan failed refunds");
        } catch (Exception e) {
            log.error("Error in scan failed refunds task", e);
        }
    }

    public void executeTimeoutScan() {
        log.info("Manual execution: scan timeout after-sales");
        afterSaleService.closeTimeoutAfterSales();
        log.info("Manual execution completed: scan timeout after-sales");
    }

    public void executeRefundRetry() {
        log.info("Manual execution: retry failed refunds");
        refundService.retryFailedRefunds();
        log.info("Manual execution completed: retry failed refunds");
    }
}
