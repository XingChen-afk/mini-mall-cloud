package com.xc.mall.common.exception;

import com.xc.mall.common.api.ResultCode;

/**
 * 业务异常。Service 层在校验失败时抛出，由全局异常处理器翻译成统一响应。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BizException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
