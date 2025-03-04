package com.xc.mall.common.security;

/**
 * 当前登录用户的精简信息，由网关透传的请求头解析而来。
 */
public class LoginUser {

    private final Long userId;
    private final String username;

    public LoginUser(Long userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}
