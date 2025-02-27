package com.xc.mall.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具：负责签发与解析 token。基于 jjwt + HS256。
 *
 * <p>token 的 subject 存用户 ID，另外放一个 {@code username} 自定义声明，
 * 网关解析后会把它们透传给下游服务。</p>
 */
public class JwtUtil {

    private static final String CLAIM_USERNAME = "username";

    private final SecretKey key;
    private final long expireMillis;
    private final String issuer;

    public JwtUtil(JwtProperties properties) {
        this(properties.getSecret(), properties.getExpireMinutes(), properties.getIssuer());
    }

    public JwtUtil(String secret, long expireMinutes, String issuer) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireMinutes * 60 * 1000;
        this.issuer = issuer;
    }

    /**
     * 为指定用户签发 token。
     */
    public String generateToken(Long userId, String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expireMillis);
        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(userId))
                .claim(CLAIM_USERNAME, username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /**
     * 解析并校验 token，返回其中的声明。
     *
     * @throws JwtException token 非法或已过期
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 校验 token 是否有效（签名正确且未过期）。
     */
    public boolean validate(String token) {
        try {
            parse(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Long getUserId(String token) {
        return Long.valueOf(parse(token).getSubject());
    }

    public String getUsername(String token) {
        return parse(token).get(CLAIM_USERNAME, String.class);
    }
}
