package com.xc.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单明细表 oms_order_item，记录下单时的商品快照。
 */
@Data
@TableName("oms_order_item")
public class OrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long productId;

    /** 下单时的商品名快照 */
    private String productName;

    /** 下单时的单价快照 */
    private BigDecimal price;

    private Integer quantity;

    private String cover;
}
