package com.xc.mall.common.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResultTest {

    @Test
    void success_should_use_success_code() {
        Result<String> result = Result.success("hi");

        assertThat(result.getCode()).isEqualTo(ResultCode.SUCCESS.getCode());
        assertThat(result.getData()).isEqualTo("hi");
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTimestamp()).isPositive();
    }

    @Test
    void failed_with_result_code_should_copy_code_and_message() {
        Result<Void> result = Result.failed(ResultCode.STOCK_NOT_ENOUGH);

        assertThat(result.getCode()).isEqualTo(2003);
        assertThat(result.getMessage()).isEqualTo("库存不足");
        assertThat(result.isSuccess()).isFalse();
    }

    @Test
    void failed_with_custom_code_should_keep_values() {
        Result<Void> result = Result.failed(9999, "自定义错误");

        assertThat(result.getCode()).isEqualTo(9999);
        assertThat(result.getMessage()).isEqualTo("自定义错误");
    }
}
