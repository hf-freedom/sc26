package com.example.aftersales.controller;

import com.example.aftersales.common.Result;
import com.example.aftersales.entity.AfterSale;
import com.example.aftersales.enums.AfterSaleType;
import com.example.aftersales.enums.ProductStatus;
import com.example.aftersales.service.AfterSaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/aftersales")
@CrossOrigin(origins = "*")
public class AfterSaleController {

    @Autowired
    private AfterSaleService afterSaleService;

    @GetMapping
    public Result<List<AfterSale>> getAllAfterSales() {
        List<AfterSale> list = afterSaleService.getAllAfterSales();
        return Result.success(list);
    }

    @GetMapping("/{afterSaleNo}")
    public Result<AfterSale> getAfterSale(@PathVariable String afterSaleNo) {
        return afterSaleService.getAfterSaleByNo(afterSaleNo)
                .map(Result::success)
                .orElseGet(() -> Result.error("After-sale not found"));
    }

    @GetMapping("/order/{orderNo}")
    public Result<List<AfterSale>> getAfterSalesByOrder(@PathVariable String orderNo) {
        List<AfterSale> list = afterSaleService.getAfterSalesByOrderNo(orderNo);
        return Result.success(list);
    }

    @PostMapping("/apply")
    public Result<AfterSale> applyAfterSale(@RequestBody Map<String, Object> request) {
        try {
            String orderNo = (String) request.get("orderNo");
            Long orderItemId = Long.valueOf(request.get("orderItemId").toString());
            String typeStr = (String) request.get("type");
            AfterSaleType type = AfterSaleType.valueOf(typeStr);
            BigDecimal applyAmount = new BigDecimal(request.get("applyAmount").toString());
            String reason = (String) request.get("reason");

            AfterSale afterSale = afterSaleService.applyAfterSale(orderNo, orderItemId, type, applyAmount, reason);
            return Result.success(afterSale);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{afterSaleNo}/approve")
    public Result<AfterSale> approveAfterSale(
            @PathVariable String afterSaleNo,
            @RequestBody Map<String, Object> request) {
        try {
            BigDecimal approvedAmount = new BigDecimal(request.get("approvedAmount").toString());
            AfterSale afterSale = afterSaleService.approveAfterSale(afterSaleNo, approvedAmount);
            return Result.success(afterSale);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{afterSaleNo}/reject")
    public Result<AfterSale> rejectAfterSale(
            @PathVariable String afterSaleNo,
            @RequestBody Map<String, Object> request) {
        try {
            String rejectReason = (String) request.get("rejectReason");
            AfterSale afterSale = afterSaleService.rejectAfterSale(afterSaleNo, rejectReason);
            return Result.success(afterSale);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{afterSaleNo}/return")
    public Result<AfterSale> userReturn(
            @PathVariable String afterSaleNo,
            @RequestBody Map<String, Object> request) {
        try {
            String logisticsCompany = (String) request.get("logisticsCompany");
            String logisticsNo = (String) request.get("logisticsNo");
            AfterSale afterSale = afterSaleService.userReturn(afterSaleNo, logisticsCompany, logisticsNo);
            return Result.success(afterSale);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{afterSaleNo}/receive")
    public Result<AfterSale> merchantReceive(
            @PathVariable String afterSaleNo,
            @RequestBody Map<String, Object> request) {
        try {
            String productStatusStr = (String) request.get("productStatus");
            ProductStatus productStatus = ProductStatus.valueOf(productStatusStr);
            AfterSale afterSale = afterSaleService.merchantReceive(afterSaleNo, productStatus);
            return Result.success(afterSale);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
