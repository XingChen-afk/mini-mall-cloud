package com.xc.mall.cart.client;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品服务返回的字段子集，购物车只关心这些。
 */
@Data
public class ProductInfo {

    private Long id;
    private String name;
    private BigDecimal price;
    private String cover;
    private Integer stock;
    private Integer status;
}
