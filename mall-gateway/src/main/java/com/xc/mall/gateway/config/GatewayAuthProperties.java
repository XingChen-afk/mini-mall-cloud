package com.xc.mall.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 网关鉴权配置，前缀 {@code mall.gateway}。
 */
@ConfigurationProperties(prefix = "mall.gateway")
public class GatewayAuthProperties {

    /** 免鉴权的路径白名单（Ant 风格） */
    private List<String> whitelist = new ArrayList<>(List.of(
            "/api/user/auth/**"
    ));

    public List<String> getWhitelist() {
        return whitelist;
    }

    public void setWhitelist(List<String> whitelist) {
        this.whitelist = whitelist;
    }
}
