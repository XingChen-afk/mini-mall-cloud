package com.xc.mall.product.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品视图对象，用于列表与详情返回，也是 Redis 缓存的载体。
 */
@Data
public class ProductVO {

    private Long id;
    private Long categoryId;
    private String name;
    private String subtitle;
    private BigDecimal price;
    private Integer stock;
    private Integer sales;
    private Integer status;
    private String cover;
    private String detail;
    private LocalDateTime createTime;
}
