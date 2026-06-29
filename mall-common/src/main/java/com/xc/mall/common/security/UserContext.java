package com.xc.mall.common.security;

import com.xc.mall.common.api.ResultCode;
import com.xc.mall.common.exception.BizException;

/**
 * 基于 ThreadLocal 的当前用户上下文。
 *
 * <p>请求进入服务时由 {@code UserContextInterceptor} 写入，请求结束后清理，
 * 业务代码通过 {@link #requireUserId()} 拿到当前用户。</p>
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getUserId();
    }

    /**
     * 获取当前用户 ID，未登录则抛出未授权异常。
     */
    public static Long requireUserId() {
        Long userId = getUserId();
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
