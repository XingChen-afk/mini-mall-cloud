package com.xc.mall.common.api;

/**
 * 全局返回码。
 *
 * <p>区间约定：</p>
 * <ul>
 *     <li>2xx/4xx/5xx —— 通用 HTTP 语义</li>
 *     <li>1xxx —— 用户相关</li>
 *     <li>2xxx —— 商品相关</li>
 *     <li>3xxx —— 购物车相关</li>
 *     <li>4xxx —— 订单相关</li>
 * </ul>
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    VALIDATE_FAILED(400, "参数校验失败"),
    UNAUTHORIZED(401, "暂未登录或登录已过期"),
    FORBIDDEN(403, "没有访问权限"),
    NOT_FOUND(404, "资源不存在"),

    USERNAME_EXISTS(1001, "用户名已存在"),
    USER_NOT_FOUND(1002, "用户不存在"),
    PASSWORD_ERROR(1003, "用户名或密码错误"),

    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    STOCK_NOT_ENOUGH(2003, "库存不足"),

    CART_EMPTY(3001, "购物车为空"),
    CART_ITEM_NOT_FOUND(3002, "购物车中没有该商品"),

    ORDER_NOT_FOUND(4001, "订单不存在"),
    ORDER_STATUS_ERROR(4002, "当前订单状态不允许该操作");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
