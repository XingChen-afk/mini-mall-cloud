package com.xc.mall.common.config;

import com.xc.mall.common.exception.GlobalExceptionHandler;
import com.xc.mall.common.web.MallWebMvcConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Servlet 应用专属装配：统一异常处理 + 当前用户拦截器。
 *
 * <p>用 {@link ConditionalOnClass} 守住 {@link WebMvcConfigurer}，这样在
 * 网关这种 WebFlux 应用里整个配置类会被直接跳过，不会触发类加载错误。</p>
 */
@AutoConfiguration
@ConditionalOnClass(WebMvcConfigurer.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class MallWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public MallWebMvcConfig mallWebMvcConfig() {
        return new MallWebMvcConfig();
    }
}
