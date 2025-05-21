package com.xc.mall.product.controller;

import com.xc.mall.common.api.PageResult;
import com.xc.mall.common.api.Result;
import com.xc.mall.product.dto.ProductDTO;
import com.xc.mall.product.dto.ProductQuery;
import com.xc.mall.product.service.ProductService;
import com.xc.mall.product.vo.ProductVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品接口。列表与详情对所有人开放，增改一般留给后台。
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Result<PageResult<ProductVO>> page(ProductQuery query) {
        return Result.success(productService.page(query));
    }

    @GetMapping("/{id}")
    public Result<ProductVO> detail(@PathVariable Long id) {
        return Result.success(productService.getDetail(id));
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody ProductDTO dto) {
        return Result.success("创建成功", productService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        productService.update(id, dto);
        return Result.success();
    }

    /**
     * 扣减库存，供订单服务通过 Feign 调用。
     */
    @PostMapping("/{id}/deduct")
    public Result<Void> deduct(@PathVariable Long id, @RequestParam int count) {
        productService.deductStock(id, count);
        return Result.success();
    }
}
