package com.xc.mall.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xc.mall.common.security.JwtUtil;
import com.xc.mall.gateway.config.GatewayAuthProperties;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AuthGlobalFilterTest {

    private final JwtUtil jwtUtil =
            new JwtUtil("gateway-unit-test-secret-key-long-enough-0123456789", 60, "test");
    private final AuthGlobalFilter filter =
            new AuthGlobalFilter(jwtUtil, new GatewayAuthProperties(), new ObjectMapper());

    private GatewayFilterChain capturingChain(AtomicReference<ServerWebExchange> sink) {
        return exchange -> {
            sink.set(exchange);
            return Mono.empty();
        };
    }

    @Test
    void whitelisted_login_path_should_pass_through() {
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/user/auth/login"));

        filter.filter(exchange, capturingChain(captured)).block();

        assertThat(captured.get()).isNotNull();
    }

    @Test
    void product_get_should_be_public() {
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/product/products/1"));

        filter.filter(exchange, capturingChain(captured)).block();

        assertThat(captured.get()).isNotNull();
    }

    @Test
    void protected_path_without_token_should_return_401() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/order/orders"));

        filter.filter(exchange, capturingChain(new AtomicReference<>())).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void valid_token_should_inject_user_headers_downstream() {
        String token = jwtUtil.generateToken(42L, "alice");
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/order/orders")
                        .header("Authorization", "Bearer " + token));

        filter.filter(exchange, capturingChain(captured)).block();

        assertThat(captured.get()).isNotNull();
        assertThat(captured.get().getRequest().getHeaders().getFirst("X-User-Id"))
                .isEqualTo("42");
        assertThat(captured.get().getRequest().getHeaders().getFirst("X-User-Name"))
                .isEqualTo("alice");
    }
}
