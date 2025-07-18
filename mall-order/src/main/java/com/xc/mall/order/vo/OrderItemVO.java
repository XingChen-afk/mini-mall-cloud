package com.xc.mall.order.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单明细项。
 */
@Data
public class OrderItemVO {

    private Long productId;
    private String productName;
    private BigDecimal price;
    private Integer quantity;
    private String cover;
}
