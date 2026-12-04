package com.example.bookstore.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bookstore")
public class BookstoreProperties {

    /**
     * 本地开发可设为 true，跳过 /api 登录校验（联调前务必关闭）。
     */
    private boolean skipApiAuth = false;

    public boolean isSkipApiAuth() {
        return skipApiAuth;
    }

    public void setSkipApiAuth(boolean skipApiAuth) {
        this.skipApiAuth = skipApiAuth;
    }
}