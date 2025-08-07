package com.xc.mall.order.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderStatusTest {

    @Test
    void fromCode_should_map_known_codes() {
        assertThat(OrderStatus.fromCode(0)).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(OrderStatus.fromCode(1)).isEqualTo(OrderStatus.PAID);
        assertThat(OrderStatus.fromCode(4)).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void descOf_should_return_chinese_label() {
        assertThat(OrderStatus.descOf(0)).isEqualTo("待付款");
        assertThat(OrderStatus.descOf(3)).isEqualTo("已完成");
        assertThat(OrderStatus.descOf(null)).isNull();
    }

    @Test
    void fromCode_should_reject_unknown_code() {
        assertThatThrownBy(() -> OrderStatus.fromCode(99))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
