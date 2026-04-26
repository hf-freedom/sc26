package com.example.aftersales.service;

import com.example.aftersales.entity.*;
import com.example.aftersales.enums.OrderStatus;
import com.example.aftersales.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class DataInitService implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CommissionRepository commissionRepository;

    @Override
    public void run(String... args) {
        log.info("Initializing test data...");
        
        initProducts();
        initOrders();
        
        log.info("Test data initialization completed.");
    }

    private void initProducts() {
        List<Product> products = new ArrayList<>();

        Product p1 = new Product();
        p1.setName("iPhone 15 Pro");
        p1.setPrice(new BigDecimal("7999.00"));
        p1.setStock(100);
        p1.setActive(true);
        p1.setImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20smartphone%20product%20photo&image_size=square");
        products.add(p1);

        Product p2 = new Product();
        p2.setName("MacBook Air M3");
        p2.setPrice(new BigDecimal("8999.00"));
        p2.setStock(50);
        p2.setActive(true);
        p2.setImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Air%20laptop%20product%20photo&image_size=square");
        products.add(p2);

        Product p3 = new Product();
        p3.setName("AirPods Pro 2");
        p3.setPrice(new BigDecimal("1899.00"));
        p3.setStock(200);
        p3.setActive(true);
        p3.setImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%20wireless%20earbuds%20product%20photo&image_size=square");
        products.add(p3);

        Product p4 = new Product();
        p4.setName("iPad Air");
        p4.setPrice(new BigDecimal("4599.00"));
        p4.setStock(80);
        p4.setActive(true);
        p4.setImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Air%20tablet%20product%20photo&image_size=square");
        products.add(p4);

        Product p5 = new Product();
        p5.setName("Apple Watch Series 9");
        p5.setPrice(new BigDecimal("2999.00"));
        p5.setStock(150);
        p5.setActive(true);
        p5.setImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20Watch%20smartwatch%20product%20photo&image_size=square");
        products.add(p5);

        productRepository.saveAll(products);
        log.info("Created {} test products", products.size());
    }

    private void initOrders() {
        List<Product> products = productRepository.findAll();

        Order order1 = createOrder("ORD20260425000001", "U001", "张三", 
                OrderStatus.SHIPPED, "SP001", "销售员小王");
        Order savedOrder1 = orderRepository.save(order1);

        if (products.size() >= 1) {
            OrderItem item1 = createOrderItem(savedOrder1, products.get(0), 1, new BigDecimal("7999.00"), new BigDecimal("100.00"));
            orderItemRepository.save(item1);
        }

        Order order2 = createOrder("ORD20260425000002", "U002", "李四", 
                OrderStatus.DELIVERED, "SP001", "销售员小王");
        Order savedOrder2 = orderRepository.save(order2);

        if (products.size() >= 3) {
            OrderItem item2 = createOrderItem(savedOrder2, products.get(2), 1, new BigDecimal("1899.00"), BigDecimal.ZERO);
            orderItemRepository.save(item2);
        }

        Order order3 = createOrder("ORD20260425000003", "U003", "王五", 
                OrderStatus.PAID, "SP002", "销售员小李");
        Order savedOrder3 = orderRepository.save(order3);

        if (products.size() >= 2) {
            OrderItem item3 = createOrderItem(savedOrder3, products.get(1), 1, new BigDecimal("8999.00"), new BigDecimal("200.00"));
            orderItemRepository.save(item3);
        }

        Order order4 = createOrder("ORD20260425000004", "U004", "赵六", 
                OrderStatus.COMPLETED, "SP001", "销售员小王");
        Order savedOrder4 = orderRepository.save(order4);

        if (products.size() >= 4) {
            OrderItem item4_1 = createOrderItem(savedOrder4, products.get(3), 1, new BigDecimal("4599.00"), BigDecimal.ZERO);
            OrderItem item4_2 = createOrderItem(savedOrder4, products.get(4), 1, new BigDecimal("2999.00"), new BigDecimal("100.00"));
            orderItemRepository.save(item4_1);
            orderItemRepository.save(item4_2);
        }

        log.info("Created 4 test orders");
    }

    private Order createOrder(String orderNo, String userId, String userName, 
                              OrderStatus status, String salesPersonId, String salesPersonName) {
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setUserName(userName);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("10000.00"));
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPaidAmount(new BigDecimal("10000.00"));
        order.setRefundedAmount(BigDecimal.ZERO);
        order.setSalesPersonId(salesPersonId);
        order.setSalesPersonName(salesPersonName);
        order.setCommissionAmount(new BigDecimal("500.00"));
        order.setCommissionSettled(status == OrderStatus.COMPLETED);
        order.setCreateTime(LocalDateTime.now().minusDays(1));
        order.setPaidTime(LocalDateTime.now().minusDays(1));
        
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED || status == OrderStatus.COMPLETED) {
            order.setShippedTime(LocalDateTime.now().minusHours(12));
        }
        if (status == OrderStatus.DELIVERED || status == OrderStatus.COMPLETED) {
            order.setDeliveredTime(LocalDateTime.now().minusHours(6));
        }
        
        return order;
    }

    private OrderItem createOrderItem(Order order, Product product, int quantity, 
                                        BigDecimal price, BigDecimal discount) {
        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setProductImage(product.getImage());
        item.setUnitPrice(price);
        item.setQuantity(quantity);
        item.setTotalAmount(price.multiply(new BigDecimal(quantity)));
        item.setDiscountAmount(discount);
        item.setPaidAmount(item.getTotalAmount().subtract(discount));
        item.setRefundedAmount(BigDecimal.ZERO);
        item.setHasAfterSale(false);
        return item;
    }
}
