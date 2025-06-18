package com.xc.mall.cart.client;

import com.xc.mall.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 调用商品服务，加入购物车时需要拿到商品的名称、价格、封面。
 */
@FeignClient(name = "mall-product", url = "${mall.product-service-url:}", path = "/products")
public interface ProductClient {

    @GetMapping("/{id}")
    Result<ProductInfo> getDetail(@PathVariable("id") Long id);
}
