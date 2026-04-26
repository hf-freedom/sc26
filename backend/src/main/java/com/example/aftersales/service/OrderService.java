package com.example.aftersales.service;

import com.example.aftersales.dto.CreateOrderRequest;
import com.example.aftersales.entity.Order;
import com.example.aftersales.entity.OrderItem;
import com.example.aftersales.entity.Product;
import com.example.aftersales.enums.OrderStatus;
import com.example.aftersales.repository.OrderItemRepository;
import com.example.aftersales.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductService productService;

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Order> getOrderByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo);
    }

    @Transactional(readOnly = true)
    public List<OrderItem> getOrderItemsByOrderNo(String orderNo) {
        return orderItemRepository.findByOrderOrderNo(orderNo);
    }

    @Transactional
    public Order createOrder(Order order, List<OrderItem> items) {
        String orderNo = generateOrderNo();
        order.setOrderNo(orderNo);
        order.setStatus(OrderStatus.PENDING_PAYMENT);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItem item : items) {
            totalAmount = totalAmount.add(item.getTotalAmount());
        }
        order.setTotalAmount(totalAmount);
        order.setPaidAmount(totalAmount.subtract(order.getDiscountAmount()));

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : items) {
            item.setOrder(savedOrder);
            orderItemRepository.save(item);
        }

        log.info("Order created: {}", orderNo);
        return savedOrder;
    }

    @Transactional
    public Order createOrderFromRequest(CreateOrderRequest request) {
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalDiscount = request.getDiscountAmount() != null 
                ? request.getDiscountAmount() : BigDecimal.ZERO;

        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productService.getProductById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemRequest.getProductId()));

            if (product.getStock() < itemRequest.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImage());
            orderItem.setUnitPrice(itemRequest.getUnitPrice() != null ? itemRequest.getUnitPrice() : product.getPrice());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setTotalAmount(orderItem.getUnitPrice().multiply(new BigDecimal(itemRequest.getQuantity())));
            orderItem.setDiscountAmount(itemRequest.getDiscountAmount() != null ? itemRequest.getDiscountAmount() : BigDecimal.ZERO);
            orderItem.setPaidAmount(orderItem.getTotalAmount().subtract(orderItem.getDiscountAmount()));
            orderItem.setRefundedAmount(BigDecimal.ZERO);
            orderItem.setHasAfterSale(false);

            orderItems.add(orderItem);
            totalAmount = totalAmount.add(orderItem.getTotalAmount());
        }

        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setUserName(request.getUserName() != null ? request.getUserName() : "User-" + request.getUserId());
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(totalDiscount);
        order.setPaidAmount(totalAmount.subtract(totalDiscount));
        order.setRefundedAmount(BigDecimal.ZERO);
        order.setSalesPersonId(request.getSalesPersonId());
        order.setSalesPersonName(request.getSalesPersonName());
        
        if (request.getSalesPersonId() != null) {
            order.setCommissionAmount(order.getPaidAmount().multiply(new BigDecimal("0.05")));
        } else {
            order.setCommissionAmount(BigDecimal.ZERO);
        }
        order.setCommissionSettled(false);

        Order savedOrder = createOrder(order, orderItems);

        for (OrderItem item : orderItems) {
            productService.deductStock(item.getProductId(), item.getQuantity());
        }

        log.info("Order created from request: {}", savedOrder.getOrderNo());
        return savedOrder;
    }

    @Transactional
    public Order payOrder(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new RuntimeException("Order cannot be paid");
        }

        order.setStatus(OrderStatus.PAID);
        order.setPaidTime(LocalDateTime.now());

        log.info("Order paid: {}", orderNo);
        return orderRepository.save(order);
    }

    @Transactional
    public Order shipOrder(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.PAID) {
            throw new RuntimeException("Order cannot be shipped");
        }

        List<OrderItem> items = orderItemRepository.findByOrderOrderNo(orderNo);
        boolean hasAfterSaleItem = items.stream()
                .anyMatch(OrderItem::getHasAfterSale);
        if (hasAfterSaleItem) {
            throw new RuntimeException("Order has after-sale items, cannot be shipped");
        }

        order.setStatus(OrderStatus.SHIPPED);
        order.setShippedTime(LocalDateTime.now());

        log.info("Order shipped: {}", orderNo);
        return orderRepository.save(order);
    }

    @Transactional
    public Order deliverOrder(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new RuntimeException("Order cannot be delivered");
        }

        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredTime(LocalDateTime.now());

        log.info("Order delivered: {}", orderNo);
        return orderRepository.save(order);
    }

    @Transactional
    public Order completeOrder(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new RuntimeException("Order cannot be completed");
        }

        order.setStatus(OrderStatus.COMPLETED);

        log.info("Order completed: {}", orderNo);
        return orderRepository.save(order);
    }

    @Transactional
    public void updateOrderStatusAfterRefund(String orderNo) {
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
            order.setStatus(OrderStatus.FULLY_REFUNDED);
        } else if (partiallyRefunded) {
            order.setStatus(OrderStatus.PARTIALLY_REFUNDED);
        }

        orderRepository.save(order);
        log.info("Order status updated after refund: {}", orderNo);
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", new Random().nextInt(1000000));
        return "ORD" + timestamp + random;
    }
}
