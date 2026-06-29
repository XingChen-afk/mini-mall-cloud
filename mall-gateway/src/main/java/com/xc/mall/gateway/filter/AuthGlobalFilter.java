package com.xc.mall.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xc.mall.common.api.Result;
import com.xc.mall.common.api.ResultCode;
import com.xc.mall.common.constant.CommonConstants;
import com.xc.mall.common.security.JwtUtil;
import com.xc.mall.gateway.config.GatewayAuthProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * 全局鉴权过滤器：校验 JWT，并把解析出的用户信息透传给下游服务。
 *
 * <p>白名单路径与所有商品的 GET 请求放行；其余请求必须带合法 token。</p>
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private static final String PRODUCT_PATH = "/api/product/**";

    private final JwtUtil jwtUtil;
    private final GatewayAuthProperties properties;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public AuthGlobalFilter(JwtUtil jwtUtil, GatewayAuthProperties properties,
                            ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (isPermitted(path, request.getMethod())) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(CommonConstants.AUTH_HEADER);
        if (authHeader == null || !authHeader.startsWith(CommonConstants.TOKEN_PREFIX)) {
            return unauthorized(exchange);
        }

        String token = authHeader.substring(CommonConstants.TOKEN_PREFIX.length());
        if (!jwtUtil.validate(token)) {
            return unauthorized(exchange);
        }

        Long userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);
        ServerHttpRequest mutated = request.mutate()
                .header(CommonConstants.USER_ID_HEADER, String.valueOf(userId))
                .header(CommonConstants.USERNAME_HEADER, username == null ? "" : username)
                .build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private boolean isPermitted(String path, HttpMethod method) {
        for (String pattern : properties.getWhitelist()) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        // 商品浏览对游客开放，但写操作仍需登录
        return HttpMethod.GET.equals(method) && pathMatcher.match(PRODUCT_PATH, path);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(Result.failed(ResultCode.UNAUTHORIZED));
        } catch (JsonProcessingException e) {
            bytes = "{\"code\":401,\"message\":\"未登录\"}".getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // 尽量早执行，先鉴权再路由
        return -100;
    }
}
