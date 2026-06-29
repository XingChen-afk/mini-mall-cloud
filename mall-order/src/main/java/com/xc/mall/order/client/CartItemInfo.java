package com.xc.mall.order.client;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车服务返回的条目，字段与 mall-cart 的 CartItem 对应。
 */
@Data
public class CartItemInfo {

    private Long productId;
    private String productName;
    private BigDecimal price;
    private String cover;
    private Integer quantity;
    private Boolean checked;
}
