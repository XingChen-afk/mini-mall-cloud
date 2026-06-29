package com.xc.mall.product.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xc.mall.common.api.PageResult;
import com.xc.mall.common.api.ResultCode;
import com.xc.mall.common.constant.CommonConstants;
import com.xc.mall.common.exception.BizException;
import com.xc.mall.product.dto.ProductDTO;
import com.xc.mall.product.dto.ProductQuery;
import com.xc.mall.product.entity.Product;
import com.xc.mall.product.mapper.ProductMapper;
import com.xc.mall.product.service.ProductService;
import com.xc.mall.product.vo.ProductVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    private final ProductMapper productMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public ProductServiceImpl(ProductMapper productMapper, StringRedisTemplate redisTemplate,
                              ObjectMapper objectMapper) {
        this.productMapper = productMapper;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public PageResult<ProductVO> page(ProductQuery query) {
        Page<Product> page = Page.of(query.getPageNum(), query.getPageSize());
        productMapper.selectPage(page, Wrappers.<Product>lambdaQuery()
                .eq(query.getCategoryId() != null, Product::getCategoryId, query.getCategoryId())
                .like(StringUtils.hasText(query.getKeyword()), Product::getName, query.getKeyword())
                .orderByDesc(Product::getId));
        List<ProductVO> list = page.getRecords().stream().map(this::toVO).toList();
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), list);
    }

    @Override
    public ProductVO getDetail(Long id) {
        String cacheKey = CommonConstants.PRODUCT_CACHE_PREFIX + id;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("命中商品缓存 id={}", id);
            return readJson(cached);
        }

        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }
        ProductVO vo = toVO(product);
        redisTemplate.opsForValue().set(cacheKey, writeJson(vo), CACHE_TTL);
        return vo;
    }

    @Override
    public Long create(ProductDTO dto) {
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        product.setSales(0);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        productMapper.insert(product);
        return product.getId();
    }

    @Override
    public void update(Long id, ProductDTO dto) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }
        BeanUtils.copyProperties(dto, product);
        product.setId(id);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);
        evictCache(id);
    }

    @Override
    public void deductStock(Long id, int count) {
        int rows = productMapper.deductStock(id, count);
        if (rows == 0) {
            throw new BizException(ResultCode.STOCK_NOT_ENOUGH);
        }
        evictCache(id);
    }

    private void evictCache(Long id) {
        redisTemplate.delete(CommonConstants.PRODUCT_CACHE_PREFIX + id);
    }

    private ProductVO toVO(Product product) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(product, vo);
        return vo;
    }

    private String writeJson(ProductVO vo) {
        try {
            return objectMapper.writeValueAsString(vo);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("商品缓存序列化失败", e);
        }
    }

    private ProductVO readJson(String json) {
        try {
            return objectMapper.readValue(json, ProductVO.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("商品缓存反序列化失败", e);
        }
    }
}
