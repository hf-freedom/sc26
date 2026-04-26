package com.example.aftersales.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderRequest {

    @NotNull(message = "用户ID不能为空")
    private String userId;

    private String userName;

    private String salesPersonId;

    private String salesPersonName;

    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotEmpty(message = "订单商品不能为空")
    @Valid
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotNull(message = "商品ID不能为空")
        private Long productId;

        private String productName;

        private String productImage;

        @NotNull(message = "单价不能为空")
        private BigDecimal unitPrice;

        @NotNull(message = "数量不能为空")
        private Integer quantity;

        private BigDecimal discountAmount = BigDecimal.ZERO;
    }
}
