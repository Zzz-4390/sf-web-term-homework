package com.campus.lostfound.config;

import com.campus.lostfound.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置，注册拦截器
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    /**
     * 需要排除拦截的路径
     */
    private static final String[] EXCLUDE_PATH_PATTERNS = {
            "/login",
            "/api/auth/login",
            "/api/auth/register",
            "/api/user/register",
            "/api/file/**",
            "/api/public/**",
            "/error",
            "/swagger**/**",
            "/webjars/**",
            "/v2/**",
            "/doc.html"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(EXCLUDE_PATH_PATTERNS);
    }

}
