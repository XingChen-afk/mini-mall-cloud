package com.xc.mall.cart.service;

import com.xc.mall.cart.dto.AddCartDTO;
import com.xc.mall.cart.model.CartItem;

import java.util.List;

/**
 * 购物车服务。所有方法都以 userId 维度操作 Redis Hash。
 */
public interface CartService {

    void addItem(Long userId, AddCartDTO dto);

    List<CartItem> list(Long userId);

    void updateQuantity(Long userId, Long productId, int quantity);

    void updateChecked(Long userId, Long productId, boolean checked);

    void removeItem(Long userId, Long productId);

    void clear(Long userId);
}
