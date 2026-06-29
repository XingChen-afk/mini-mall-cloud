package com.xc.mall.product.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xc.mall.common.constant.CommonConstants;
import com.xc.mall.common.exception.BizException;
import com.xc.mall.product.entity.Product;
import com.xc.mall.product.mapper.ProductMapper;
import com.xc.mall.product.service.impl.ProductServiceImpl;
import com.xc.mall.product.vo.ProductVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProductServiceImplTest {

    @Mock
    private ProductMapper productMapper;
    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOps;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        productService = new ProductServiceImpl(productMapper, redisTemplate, objectMapper);
    }

    private Product sampleProduct() {
        Product p = new Product();
        p.setId(1L);
        p.setName("机械键盘");
        p.setPrice(new BigDecimal("299.00"));
        p.setStock(10);
        p.setSales(0);
        p.setStatus(1);
        return p;
    }

    @Test
    void getDetail_cache_miss_should_query_db_and_populate_cache() {
        when(valueOps.get(CommonConstants.PRODUCT_CACHE_PREFIX + 1)).thenReturn(null);
        when(productMapper.selectById(1L)).thenReturn(sampleProduct());

        ProductVO vo = productService.getDetail(1L);

        assertThat(vo.getName()).isEqualTo("机械键盘");
        verify(valueOps).set(eq(CommonConstants.PRODUCT_CACHE_PREFIX + 1), any(), any());
    }

    @Test
    void getDetail_cache_hit_should_not_touch_db() throws Exception {
        ProductVO cached = new ProductVO();
        cached.setId(1L);
        cached.setName("缓存里的键盘");
        cached.setPrice(new BigDecimal("88.00"));
        when(valueOps.get(CommonConstants.PRODUCT_CACHE_PREFIX + 1))
                .thenReturn(objectMapper.writeValueAsString(cached));

        ProductVO vo = productService.getDetail(1L);

        assertThat(vo.getName()).isEqualTo("缓存里的键盘");
        verify(productMapper, never()).selectById(any());
    }

    @Test
    void getDetail_missing_should_throw() {
        when(valueOps.get(any())).thenReturn(null);
        when(productMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> productService.getDetail(99L))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("商品不存在");
    }

    @Test
    void deductStock_should_throw_when_not_enough() {
        when(productMapper.deductStock(1L, 5)).thenReturn(0);

        assertThatThrownBy(() -> productService.deductStock(1L, 5))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("库存不足");
    }

    @Test
    void deductStock_should_evict_cache_on_success() {
        when(productMapper.deductStock(1L, 2)).thenReturn(1);

        productService.deductStock(1L, 2);

        verify(redisTemplate).delete(CommonConstants.PRODUCT_CACHE_PREFIX + 1);
    }
}
