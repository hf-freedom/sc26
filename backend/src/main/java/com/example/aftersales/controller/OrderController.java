package com.example.aftersales.controller;

import com.example.aftersales.common.Result;
import com.example.aftersales.dto.CreateOrderRequest;
import com.example.aftersales.entity.Order;
import com.example.aftersales.entity.OrderItem;
import com.example.aftersales.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public Result<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return Result.success(orders);
    }

    @GetMapping("/{orderNo}")
    public Result<Order> getOrderByNo(@PathVariable String orderNo) {
        return orderService.getOrderByOrderNo(orderNo)
                .map(Result::success)
                .orElseGet(() -> Result.error("Order not found"));
    }

    @GetMapping("/{orderNo}/items")
    public Result<List<OrderItem>> getOrderItems(@PathVariable String orderNo) {
        List<OrderItem> items = orderService.getOrderItemsByOrderNo(orderNo);
        return Result.success(items);
    }

    @PostMapping
    public Result<Order> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        try {
            Order order = orderService.createOrderFromRequest(request);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{orderNo}/pay")
    public Result<Order> payOrder(@PathVariable String orderNo) {
        try {
            Order order = orderService.payOrder(orderNo);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{orderNo}/ship")
    public Result<Order> shipOrder(@PathVariable String orderNo) {
        try {
            Order order = orderService.shipOrder(orderNo);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{orderNo}/deliver")
    public Result<Order> deliverOrder(@PathVariable String orderNo) {
        try {
            Order order = orderService.deliverOrder(orderNo);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{orderNo}/complete")
    public Result<Order> completeOrder(@PathVariable String orderNo) {
        try {
            Order order = orderService.completeOrder(orderNo);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
