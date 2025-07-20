package com.xc.mall.order.service;

import com.xc.mall.common.api.PageResult;
import com.xc.mall.order.vo.OrderDetailVO;
import com.xc.mall.order.vo.OrderVO;

/**
 * 订单服务。
 */
public interface OrderService {

    /**
     * 用购物车中已勾选的商品生成订单。
     *
     * @return 新订单详情
     */
    OrderDetailVO createFromCart(Long userId);

    OrderDetailVO getDetail(Long userId, Long orderId);

    PageResult<OrderVO> pageByUser(Long userId, long pageNum, long pageSize);

    void pay(Long userId, Long orderId);

    void cancel(Long userId, Long orderId);
}
