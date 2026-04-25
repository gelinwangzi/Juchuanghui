package com.juchuanghui.config;

import com.juchuanghui.interceptor.AdminLoginInterceptor;
import com.juchuanghui.interceptor.UserLoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 拦截器配置
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    private UserLoginInterceptor userLoginInterceptor;

    @Autowired
    private AdminLoginInterceptor adminLoginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 用户端拦截器
        registry.addInterceptor(userLoginInterceptor)
                .addPathPatterns("/api/user/**", "/api/order/**", "/api/resource/download/**")
                .excludePathPatterns(
                        "/api/user/login",
                        "/api/user/sendCode",
                        "/api/order/notify",
                        "/api/resource/list",
                        "/api/resource/detail",
                        "/api/category/list",
                        "/api/system/config"
                );

        // 管理端拦截器
        registry.addInterceptor(adminLoginInterceptor)
                .addPathPatterns("/api/admin/**")
                .excludePathPatterns("/api/admin/login");
    }
}
