package com.xc.mall.cart.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 购物车里的一条商品。以 JSON 形式存在 Redis Hash 的 value 中。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    private Long productId;
    private String productName;
    private BigDecimal price;
    private String cover;
    private Integer quantity;

    /** 是否勾选结算 */
    private Boolean checked;
}
