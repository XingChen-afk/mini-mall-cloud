package com.xc.mall.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 相关配置，前缀 {@code mall.jwt}。
 *
 * <p>注意：{@code secret} 用于 HS256 签名，长度至少 32 字节（256 bit），
 * 生产环境务必通过环境变量覆盖默认值。</p>
 */
@ConfigurationProperties(prefix = "mall.jwt")
public class JwtProperties {

    /** 签名密钥，默认值仅用于本地开发 */
    private String secret = "mini-mall-cloud-default-secret-key-please-override-32bytes";

    /** token 有效期（分钟） */
    private long expireMinutes = 120;

    /** 签发者 */
    private String issuer = "mini-mall-cloud";

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpireMinutes() {
        return expireMinutes;
    }

    public void setExpireMinutes(long expireMinutes) {
        this.expireMinutes = expireMinutes;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }
}
