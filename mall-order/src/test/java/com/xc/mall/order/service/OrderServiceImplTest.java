package com.xc.mall.order.service;

import com.xc.mall.common.api.Result;
import com.xc.mall.common.api.ResultCode;
import com.xc.mall.common.exception.BizException;
import com.xc.mall.order.client.CartClient;
import com.xc.mall.order.client.CartItemInfo;
import com.xc.mall.order.client.ProductClient;
import com.xc.mall.order.entity.Order;
import com.xc.mall.order.entity.OrderItem;
import com.xc.mall.order.enums.OrderStatus;
import com.xc.mall.order.mapper.OrderItemMapper;
import com.xc.mall.order.mapper.OrderMapper;
import com.xc.mall.order.service.impl.OrderServiceImpl;
import com.xc.mall.order.vo.OrderDetailVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderItemMapper orderItemMapper;
    @Mock
    private CartClient cartClient;
    @Mock
    private ProductClient productClient;

    private OrderServiceImpl orderService() {
        return new OrderServiceImpl(orderMapper, orderItemMapper, cartClient, productClient);
    }

    private CartItemInfo checkedItem(long productId, String name, String price, int qty) {
        CartItemInfo item = new CartItemInfo();
        item.setProductId(productId);
        item.setProductName(name);
        item.setPrice(new BigDecimal(price));
        item.setQuantity(qty);
        item.setChecked(true);
        return item;
    }

    @Test
    void create_should_throw_when_no_checked_items() {
        when(cartClient.listItems(1L)).thenReturn(Result.success(List.of()));

        assertThatThrownBy(() -> orderService().createFromCart(1L))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("购物车为空");
    }

    @Test
    void create_should_deduct_stock_persist_and_clear_cart() {
        when(cartClient.listItems(1L)).thenReturn(Result.success(
                List.of(checkedItem(10L, "键盘", "100.00", 2))));
        when(productClient.deductStock(10L, 2)).thenReturn(Result.success());
        when(orderMapper.insert(any(Order.class))).thenAnswer(inv -> {
            inv.getArgument(0, Order.class).setId(99L);
            return 1;
        });
        when(cartClient.clear(1L)).thenReturn(Result.success());

        OrderDetailVO detail = orderService().createFromCart(1L);

        assertThat(detail.getTotalAmount()).isEqualByComparingTo("200.00");
        assertThat(detail.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT.getCode());
        assertThat(detail.getItems()).hasSize(1);
        verify(productClient).deductStock(10L, 2);
        verify(orderItemMapper, times(1)).insert(any(OrderItem.class));
        verify(cartClient).clear(1L);
    }

    @Test
    void create_should_fail_when_stock_not_enough() {
        when(cartClient.listItems(1L)).thenReturn(Result.success(
                List.of(checkedItem(10L, "键盘", "100.00", 2))));
        when(productClient.deductStock(10L, 2))
                .thenReturn(Result.failed(ResultCode.STOCK_NOT_ENOUGH));

        assertThatThrownBy(() -> orderService().createFromCart(1L))
                .isInstanceOf(BizException.class);
        verify(orderMapper, never()).insert(any(Order.class));
    }

    @Test
    void pay_should_move_pending_order_to_paid() {
        Order order = new Order();
        order.setId(5L);
        order.setUserId(1L);
        order.setStatus(OrderStatus.PENDING_PAYMENT.getCode());
        when(orderMapper.selectById(5L)).thenReturn(order);

        orderService().pay(1L, 5L);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID.getCode());
        verify(orderMapper).updateById(order);
    }

    @Test
    void pay_should_reject_when_not_pending() {
        Order order = new Order();
        order.setId(5L);
        order.setUserId(1L);
        order.setStatus(OrderStatus.PAID.getCode());
        when(orderMapper.selectById(5L)).thenReturn(order);

        assertThatThrownBy(() -> orderService().pay(1L, 5L))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("订单状态");
    }

    @Test
    void detail_should_reject_other_users_order() {
        Order order = new Order();
        order.setId(5L);
        order.setUserId(2L);
        when(orderMapper.selectById(5L)).thenReturn(order);

        assertThatThrownBy(() -> orderService().getDetail(1L, 5L))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("订单不存在");
    }
}
