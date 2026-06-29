package com.xc.mall.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情，包含明细列表。
 */
@Data
public class OrderDetailVO {

    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private Integer status;
    private String statusDesc;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
    private List<OrderItemVO> items;
}
