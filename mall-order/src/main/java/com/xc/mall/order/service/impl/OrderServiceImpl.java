package com.xc.mall.order.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xc.mall.common.api.PageResult;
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
import com.xc.mall.order.service.OrderService;
import com.xc.mall.order.vo.OrderDetailVO;
import com.xc.mall.order.vo.OrderItemVO;
import com.xc.mall.order.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_NO_FMT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartClient cartClient;
    private final ProductClient productClient;

    public OrderServiceImpl(OrderMapper orderMapper, OrderItemMapper orderItemMapper,
                            CartClient cartClient, ProductClient productClient) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartClient = cartClient;
        this.productClient = productClient;
    }

    @Override
    @Transactional
    public OrderDetailVO createFromCart(Long userId) {
        List<CartItemInfo> checkedItems = loadCheckedItems(userId);
        if (checkedItems.isEmpty()) {
            throw new BizException(ResultCode.CART_EMPTY);
        }

        // 先扣库存，任一商品库存不足则整单失败
        for (CartItemInfo item : checkedItems) {
            Result<Void> deduct = productClient.deductStock(item.getProductId(), item.getQuantity());
            if (deduct == null || !deduct.isSuccess()) {
                throw new BizException(ResultCode.STOCK_NOT_ENOUGH,
                        "商品「" + item.getProductName() + "」库存不足");
            }
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(calcTotal(checkedItems));
        order.setStatus(OrderStatus.PENDING_PAYMENT.getCode());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);

        List<OrderItem> records = new ArrayList<>();
        for (CartItemInfo item : checkedItems) {
            OrderItem record = new OrderItem();
            record.setOrderId(order.getId());
            record.setProductId(item.getProductId());
            record.setProductName(item.getProductName());
            record.setPrice(item.getPrice());
            record.setQuantity(item.getQuantity());
            record.setCover(item.getCover());
            orderItemMapper.insert(record);
            records.add(record);
        }

        // TODO: 目前下单后清空整个购物车，后续应只移除已结算的商品
        cartClient.clear(userId);

        return toDetailVO(order, records);
    }

    private OrderDetailVO toDetailVO(Order order, List<OrderItem> items) {
        OrderDetailVO vo = new OrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusDesc(OrderStatus.descOf(order.getStatus()));
        vo.setItems(items.stream().map(this::toItemVO).toList());
        return vo;
    }

    @Override
    public OrderDetailVO getDetail(Long userId, Long orderId) {
        Order order = requireOwnedOrder(userId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(
                Wrappers.<OrderItem>lambdaQuery().eq(OrderItem::getOrderId, orderId));
        return toDetailVO(order, items);
    }

    @Override
    public PageResult<OrderVO> pageByUser(Long userId, long pageNum, long pageSize) {
        Page<Order> page = Page.of(pageNum, pageSize);
        orderMapper.selectPage(page, Wrappers.<Order>lambdaQuery()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getId));
        List<OrderVO> list = page.getRecords().stream().map(this::toOrderVO).toList();
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), list);
    }

    @Override
    public void pay(Long userId, Long orderId) {
        Order order = requireOwnedOrder(userId, orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT.getCode()) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(OrderStatus.PAID.getCode());
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    public void cancel(Long userId, Long orderId) {
        Order order = requireOwnedOrder(userId, orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT.getCode()) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(OrderStatus.CANCELLED.getCode());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    private List<CartItemInfo> loadCheckedItems(Long userId) {
        Result<List<CartItemInfo>> result = cartClient.listItems(userId);
        if (result == null || !result.isSuccess() || result.getData() == null) {
            throw new BizException(ResultCode.CART_EMPTY);
        }
        return result.getData().stream()
                .filter(it -> Boolean.TRUE.equals(it.getChecked()))
                .toList();
    }

    private Order requireOwnedOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    private BigDecimal calcTotal(List<CartItemInfo> items) {
        return items.stream()
                .map(it -> it.getPrice().multiply(BigDecimal.valueOf(it.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateOrderNo() {
        return ORDER_NO_FMT.format(LocalDateTime.now())
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    private OrderItemVO toItemVO(OrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        BeanUtils.copyProperties(item, vo);
        return vo;
    }

    private OrderVO toOrderVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusDesc(OrderStatus.descOf(order.getStatus()));
        return vo;
    }
}
