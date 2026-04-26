package com.example.aftersales.controller;

import com.example.aftersales.common.Result;
import com.example.aftersales.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @PostMapping("/timeout-scan")
    public Result<String> executeTimeoutScan() {
        try {
            scheduledTaskService.executeTimeoutScan();
            return Result.success("Timeout scan executed successfully");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/refund-retry")
    public Result<String> executeRefundRetry() {
        try {
            scheduledTaskService.executeRefundRetry();
            return Result.success("Refund retry executed successfully");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
