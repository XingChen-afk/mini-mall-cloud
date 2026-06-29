package com.xc.mall.order.client;

import com.xc.mall.common.api.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 调用商品服务扣减库存。
 */
@FeignClient(name = "mall-product", url = "${mall.product-service-url:}", path = "/products")
public interface ProductClient {

    @PostMapping("/{id}/deduct")
    Result<Void> deductStock(@PathVariable("id") Long id, @RequestParam("count") int count);
}
