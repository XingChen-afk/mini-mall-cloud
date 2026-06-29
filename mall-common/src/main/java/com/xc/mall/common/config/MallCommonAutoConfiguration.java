package com.xc.mall.common.config;

import com.xc.mall.common.security.JwtProperties;
import com.xc.mall.common.security.JwtUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * mall-common 的核心自动装配：JWT 工具。对 Servlet / WebFlux 应用都适用，
 * 因此这里不引用任何 Web MVC 专属类型。
 *
 * @see MallWebAutoConfiguration Servlet 专属的异常处理与拦截器装配
 */
@AutoConfiguration
@EnableConfigurationProperties(JwtProperties.class)
public class MallCommonAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtUtil jwtUtil(JwtProperties properties) {
        return new JwtUtil(properties);
    }
}
