package com.example.bookstore.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final StaffApiInterceptor staffApiInterceptor;
    private final CustomerWebInterceptor customerWebInterceptor;

    public WebMvcConfig(
            StaffApiInterceptor staffApiInterceptor, CustomerWebInterceptor customerWebInterceptor) {
        this.staffApiInterceptor = staffApiInterceptor;
        this.customerWebInterceptor = customerWebInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(staffApiInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/auth/health");

        registry.addInterceptor(customerWebInterceptor)
                .addPathPatterns("/web/**")
                .excludePathPatterns("/web/books/**", "/web/login", "/web/register");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "/web/books");
    }
}