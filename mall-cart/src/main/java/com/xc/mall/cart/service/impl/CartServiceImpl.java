package com.xc.mall.cart.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xc.mall.cart.client.ProductClient;
import com.xc.mall.cart.client.ProductInfo;
import com.xc.mall.cart.dto.AddCartDTO;
import com.xc.mall.cart.model.CartItem;
import com.xc.mall.cart.service.CartService;
import com.xc.mall.common.api.Result;
import com.xc.mall.common.api.ResultCode;
import com.xc.mall.common.constant.CommonConstants;
import com.xc.mall.common.exception.BizException;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private final StringRedisTemplate redisTemplate;
    private final ProductClient productClient;
    private final ObjectMapper objectMapper;

    public CartServiceImpl(StringRedisTemplate redisTemplate, ProductClient productClient,
                           ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.productClient = productClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public void addItem(Long userId, AddCartDTO dto) {
        HashOperations<String, String, String> ops = redisTemplate.opsForHash();
        String key = cartKey(userId);
        String field = String.valueOf(dto.getProductId());

        String existing = ops.get(key, field);
        CartItem item;
        if (existing != null) {
            item = read(existing);
            item.setQuantity(item.getQuantity() + dto.getQuantity());
        } else {
            ProductInfo product = fetchProduct(dto.getProductId());
            item = new CartItem(product.getId(), product.getName(), product.getPrice(),
                    product.getCover(), dto.getQuantity(), true);
        }
        ops.put(key, field, write(item));
    }

    @Override
    public List<CartItem> list(Long userId) {
        HashOperations<String, String, String> ops = redisTemplate.opsForHash();
        List<CartItem> items = new ArrayList<>();
        for (String value : ops.values(cartKey(userId))) {
            items.add(read(value));
        }
        items.sort(Comparator.comparing(CartItem::getProductId));
        return items;
    }

    @Override
    public void updateQuantity(Long userId, Long productId, int quantity) {
        if (quantity <= 0) {
            removeItem(userId, productId);
            return;
        }
        CartItem item = requireItem(userId, productId);
        item.setQuantity(quantity);
        redisTemplate.<String, String>opsForHash()
                .put(cartKey(userId), String.valueOf(productId), write(item));
    }

    @Override
    public void updateChecked(Long userId, Long productId, boolean checked) {
        CartItem item = requireItem(userId, productId);
        item.setChecked(checked);
        redisTemplate.<String, String>opsForHash()
                .put(cartKey(userId), String.valueOf(productId), write(item));
    }

    @Override
    public void removeItem(Long userId, Long productId) {
        redisTemplate.opsForHash().delete(cartKey(userId), String.valueOf(productId));
    }

    @Override
    public void clear(Long userId) {
        redisTemplate.delete(cartKey(userId));
    }

    private CartItem requireItem(Long userId, Long productId) {
        String value = redisTemplate.<String, String>opsForHash()
                .get(cartKey(userId), String.valueOf(productId));
        if (value == null) {
            throw new BizException(ResultCode.CART_ITEM_NOT_FOUND);
        }
        return read(value);
    }

    private ProductInfo fetchProduct(Long productId) {
        Result<ProductInfo> result = productClient.getDetail(productId);
        if (result == null || !result.isSuccess() || result.getData() == null) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }
        ProductInfo product = result.getData();
        if (product.getStatus() != null && product.getStatus() == 0) {
            throw new BizException(ResultCode.PRODUCT_OFF_SHELF);
        }
        return product;
    }

    private String cartKey(Long userId) {
        return CommonConstants.CART_KEY_PREFIX + userId;
    }

    private String write(CartItem item) {
        try {
            return objectMapper.writeValueAsString(item);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("购物车序列化失败", e);
        }
    }

    private CartItem read(String json) {
        try {
            return objectMapper.readValue(json, CartItem.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("购物车反序列化失败", e);
        }
    }
}
