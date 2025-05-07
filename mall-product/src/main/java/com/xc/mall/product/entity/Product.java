package com.xc.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品表 pms_product。
 */
@Data
@TableName("pms_product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long categoryId;

    private String name;

    private String subtitle;

    private BigDecimal price;

    private Integer stock;

    private Integer sales;

    /** 1 上架，0 下架 */
    private Integer status;

    /** 封面图 URL */
    private String cover;

    /** 图文详情 */
    private String detail;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
