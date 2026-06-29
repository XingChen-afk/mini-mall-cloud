package com.xc.mall.cart.controller;

import com.xc.mall.cart.dto.AddCartDTO;
import com.xc.mall.cart.model.CartItem;
import com.xc.mall.cart.service.CartService;
import com.xc.mall.common.api.Result;
import com.xc.mall.common.security.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 购物车接口。面向用户的接口从 {@link UserContext} 取当前用户，
 * {@code /cart/inner/**} 留给订单服务等内部调用。
 */
@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody AddCartDTO dto) {
        cartService.addItem(UserContext.requireUserId(), dto);
        return Result.success();
    }

    @GetMapping
    public Result<List<CartItem>> list() {
        return Result.success(cartService.list(UserContext.requireUserId()));
    }

    @PutMapping("/{productId}")
    public Result<Void> updateQuantity(@PathVariable Long productId, @RequestParam int quantity) {
        cartService.updateQuantity(UserContext.requireUserId(), productId, quantity);
        return Result.success();
    }

    @PutMapping("/{productId}/checked")
    public Result<Void> updateChecked(@PathVariable Long productId, @RequestParam boolean checked) {
        cartService.updateChecked(UserContext.requireUserId(), productId, checked);
        return Result.success();
    }

    @DeleteMapping("/{productId}")
    public Result<Void> remove(@PathVariable Long productId) {
        cartService.removeItem(UserContext.requireUserId(), productId);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> clear() {
        cartService.clear(UserContext.requireUserId());
        return Result.success();
    }

    // ---- 内部接口：供订单服务调用 ----

    @GetMapping("/inner/{userId}")
    public Result<List<CartItem>> innerList(@PathVariable Long userId) {
        return Result.success(cartService.list(userId));
    }

    @DeleteMapping("/inner/{userId}")
    public Result<Void> innerClear(@PathVariable Long userId) {
        cartService.clear(userId);
        return Result.success();
    }
}
