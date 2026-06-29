package com.xc.mall.product.service;

import com.xc.mall.common.api.PageResult;
import com.xc.mall.product.dto.ProductDTO;
import com.xc.mall.product.dto.ProductQuery;
import com.xc.mall.product.vo.ProductVO;

/**
 * 商品服务。
 */
public interface ProductService {

    PageResult<ProductVO> page(ProductQuery query);

    /**
     * 商品详情，优先读 Redis 缓存。
     */
    ProductVO getDetail(Long id);

    Long create(ProductDTO dto);

    void update(Long id, ProductDTO dto);

    /**
     * 扣减库存，库存不足时抛出业务异常。下单时由订单服务调用。
     */
    void deductStock(Long id, int count);
}
