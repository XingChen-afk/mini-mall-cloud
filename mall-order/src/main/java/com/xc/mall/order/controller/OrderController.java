package com.xc.mall.order.controller;

import com.xc.mall.common.api.PageResult;
import com.xc.mall.common.api.Result;
import com.xc.mall.common.security.UserContext;
import com.xc.mall.order.service.OrderService;
import com.xc.mall.order.vo.OrderDetailVO;
import com.xc.mall.order.vo.OrderVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单接口，全部需要登录。
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 用购物车选中的商品下单。
     */
    @PostMapping
    public Result<OrderDetailVO> create() {
        return Result.success(orderService.createFromCart(UserContext.requireUserId()));
    }

    @GetMapping
    public Result<PageResult<OrderVO>> page(@RequestParam(defaultValue = "1") long pageNum,
                                            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(orderService.pageByUser(UserContext.requireUserId(), pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getDetail(UserContext.requireUserId(), id));
    }

    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.pay(UserContext.requireUserId(), id);
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(UserContext.requireUserId(), id);
        return Result.success();
    }
}
