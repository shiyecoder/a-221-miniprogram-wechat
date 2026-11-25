package com.waimai.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

/**
 * Web MVC 配置类
 * 配置跨域、静态资源映射、拦截器等
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 文件上传路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /** JWT 拦截器 */
    @Autowired
    private JwtInterceptor jwtInterceptor;

    /**
     * 配置跨域访问规则
     * 开发阶段允许所有来源访问
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 配置静态资源映射
     * 将上传文件目录映射为可访问的URL路径
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射文件上传路径，使上传的文件可以通过 /uploads/** 访问
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);
    }

    /**
     * 配置拦截器
     * JWT 拦截器对所有请求进行拦截，排除登录、注册、文件访问等接口
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/**",
                        "/api/file/**"
                );
    }
}
