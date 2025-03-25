package com.xc.mall.common.web;

import com.xc.mall.common.constant.CommonConstants;
import com.xc.mall.common.security.LoginUser;
import com.xc.mall.common.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 从网关透传的请求头里解析当前用户，写入 {@link UserContext}。
 *
 * <p>下游服务信任网关已完成鉴权，这里只负责取出 userId / username，
 * 不再重复校验 token。</p>
 */
public class UserContextInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userId = request.getHeader(CommonConstants.USER_ID_HEADER);
        if (StringUtils.hasText(userId)) {
            String username = request.getHeader(CommonConstants.USERNAME_HEADER);
            UserContext.set(new LoginUser(Long.valueOf(userId), username));
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
