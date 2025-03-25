package com.xc.mall.common.config;

import com.xc.mall.common.exception.GlobalExceptionHandler;
import com.xc.mall.common.security.JwtProperties;
import com.xc.mall.common.security.JwtUtil;
import com.xc.mall.common.web.MallWebMvcConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * mall-common 的自动装配入口。各服务只要依赖本模块即可获得：
 * 统一异常处理、JWT 工具、当前用户拦截器。
 */
@AutoConfiguration
@EnableConfigurationProperties(JwtProperties.class)
public class MallCommonAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtUtil jwtUtil(JwtProperties properties) {
        return new JwtUtil(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public MallWebMvcConfig mallWebMvcConfig() {
        return new MallWebMvcConfig();
    }
}
