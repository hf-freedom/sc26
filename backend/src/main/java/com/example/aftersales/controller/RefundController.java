package com.example.aftersales.controller;

import com.example.aftersales.common.Result;
import com.example.aftersales.entity.Refund;
import com.example.aftersales.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/refunds")
@CrossOrigin(origins = "*")
public class RefundController {

    @Autowired
    private RefundService refundService;

    @GetMapping
    public Result<List<Refund>> getAllRefunds() {
        List<Refund> list = refundService.getAllRefunds();
        return Result.success(list);
    }

    @GetMapping("/{refundNo}")
    public Result<Refund> getRefund(@PathVariable String refundNo) {
        return refundService.getRefundByNo(refundNo)
                .map(Result::success)
                .orElseGet(() -> Result.error("Refund not found"));
    }

    @GetMapping("/failed")
    public Result<List<Refund>> getFailedRefunds() {
        List<Refund> list = refundService.getFailedRefunds();
        return Result.success(list);
    }

    @PostMapping("/process/{afterSaleNo}")
    public Result<Refund> processRefund(@PathVariable String afterSaleNo) {
        try {
            Refund refund = refundService.processRefund(afterSaleNo);
            return Result.success(refund);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/retry")
    public Result<String> retryFailedRefunds() {
        try {
            refundService.retryFailedRefunds();
            return Result.success("Refund retry completed");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
