package com.xc.mall.order.enums;

/**
 * 订单状态机。
 *
 * <pre>
 * 待付款 --付款--> 已付款 --发货--> 已发货 --确认收货--> 已完成
 *   |
 *   +--取消--> 已取消
 * </pre>
 */
public enum OrderStatus {

    PENDING_PAYMENT(0, "待付款"),
    PAID(1, "已付款"),
    SHIPPED(2, "已发货"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static OrderStatus fromCode(int code) {
        for (OrderStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知订单状态码: " + code);
    }

    public static String descOf(Integer code) {
        return code == null ? null : fromCode(code).getDesc();
    }
}
