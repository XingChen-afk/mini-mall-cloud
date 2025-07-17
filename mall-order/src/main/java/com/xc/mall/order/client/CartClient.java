package com.xc.mall.order.client;

import com.xc.mall.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 调用购物车服务：下单时读取选中的商品，下单成功后清空购物车。
 */
@FeignClient(name = "mall-cart", url = "${mall.cart-service-url:}", path = "/cart")
public interface CartClient {

    @GetMapping("/inner/{userId}")
    Result<List<CartItemInfo>> listItems(@PathVariable("userId") Long userId);

    @DeleteMapping("/inner/{userId}")
    Result<Void> clear(@PathVariable("userId") Long userId);
}
