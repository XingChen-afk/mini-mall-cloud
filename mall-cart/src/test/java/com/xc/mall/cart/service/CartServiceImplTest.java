package com.xc.mall.cart.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xc.mall.cart.client.ProductClient;
import com.xc.mall.cart.client.ProductInfo;
import com.xc.mall.cart.dto.AddCartDTO;
import com.xc.mall.cart.model.CartItem;
import com.xc.mall.cart.service.impl.CartServiceImpl;
import com.xc.mall.common.api.Result;
import com.xc.mall.common.exception.BizException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.util.List;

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
class CartServiceImplTest {

    private static final long USER_ID = 100L;
    private static final String KEY = "mall:cart:100";

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private HashOperations<String, String, String> hashOps;
    @Mock
    private ProductClient productClient;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.<String, String>opsForHash()).thenReturn(hashOps);
        cartService = new CartServiceImpl(redisTemplate, productClient, objectMapper);
    }

    private ProductInfo product() {
        ProductInfo p = new ProductInfo();
        p.setId(1L);
        p.setName("耳机");
        p.setPrice(new BigDecimal("199.00"));
        p.setStatus(1);
        return p;
    }

    @Test
    void add_new_item_should_fetch_product_and_store() throws Exception {
        when(hashOps.get(KEY, "1")).thenReturn(null);
        when(productClient.getDetail(1L)).thenReturn(Result.success(product()));

        AddCartDTO dto = new AddCartDTO();
        dto.setProductId(1L);
        dto.setQuantity(2);
        cartService.addItem(USER_ID, dto);

        ArgumentCaptor<String> json = ArgumentCaptor.forClass(String.class);
        verify(hashOps).put(eq(KEY), eq("1"), json.capture());
        CartItem saved = objectMapper.readValue(json.getValue(), CartItem.class);
        assertThat(saved.getQuantity()).isEqualTo(2);
        assertThat(saved.getProductName()).isEqualTo("耳机");
    }

    @Test
    void add_existing_item_should_accumulate_quantity() throws Exception {
        CartItem existing = new CartItem(1L, "耳机", new BigDecimal("199.00"), null, 3, true);
        when(hashOps.get(KEY, "1")).thenReturn(objectMapper.writeValueAsString(existing));

        AddCartDTO dto = new AddCartDTO();
        dto.setProductId(1L);
        dto.setQuantity(2);
        cartService.addItem(USER_ID, dto);

        ArgumentCaptor<String> json = ArgumentCaptor.forClass(String.class);
        verify(hashOps).put(eq(KEY), eq("1"), json.capture());
        assertThat(objectMapper.readValue(json.getValue(), CartItem.class).getQuantity()).isEqualTo(5);
        verify(productClient, never()).getDetail(any());
    }

    @Test
    void add_should_fail_when_product_missing() {
        when(hashOps.get(KEY, "1")).thenReturn(null);
        when(productClient.getDetail(1L)).thenReturn(Result.failed(
                com.xc.mall.common.api.ResultCode.PRODUCT_NOT_FOUND));

        AddCartDTO dto = new AddCartDTO();
        dto.setProductId(1L);
        dto.setQuantity(1);

        assertThatThrownBy(() -> cartService.addItem(USER_ID, dto))
                .isInstanceOf(BizException.class);
    }

    @Test
    void list_should_return_all_items_sorted() throws Exception {
        CartItem a = new CartItem(2L, "鼠标", new BigDecimal("99"), null, 1, true);
        CartItem b = new CartItem(1L, "耳机", new BigDecimal("199"), null, 1, true);
        when(hashOps.values(KEY)).thenReturn(List.of(
                objectMapper.writeValueAsString(a), objectMapper.writeValueAsString(b)));

        List<CartItem> items = cartService.list(USER_ID);

        assertThat(items).hasSize(2);
        assertThat(items.get(0).getProductId()).isEqualTo(1L);
    }

    @Test
    void update_quantity_to_zero_should_remove_item() {
        cartService.updateQuantity(USER_ID, 1L, 0);

        verify(hashOps).delete(KEY, "1");
    }

    @Test
    void remove_item_should_delete_field() {
        cartService.removeItem(USER_ID, 5L);

        verify(hashOps).delete(KEY, "5");
    }
}
