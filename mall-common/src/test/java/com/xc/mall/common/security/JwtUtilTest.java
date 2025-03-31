package com.xc.mall.common.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private final JwtUtil jwtUtil =
            new JwtUtil("unit-test-secret-key-which-is-long-enough-1234567890", 60, "test");

    @Test
    void generated_token_can_be_parsed_back() {
        String token = jwtUtil.generateToken(42L, "alice");

        assertThat(jwtUtil.validate(token)).isTrue();
        assertThat(jwtUtil.getUserId(token)).isEqualTo(42L);
        assertThat(jwtUtil.getUsername(token)).isEqualTo("alice");
    }

    @Test
    void token_signed_with_other_secret_should_not_validate() {
        JwtUtil other =
                new JwtUtil("a-completely-different-secret-key-0987654321-abcdef", 60, "test");
        String token = other.generateToken(1L, "bob");

        assertThat(jwtUtil.validate(token)).isFalse();
    }

    @Test
    void garbage_token_should_not_validate() {
        assertThat(jwtUtil.validate("not-a-real-token")).isFalse();
    }
}
