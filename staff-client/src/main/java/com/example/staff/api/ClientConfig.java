package com.example.staff.api;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 读取客户端服务器地址：优先 -Dbookstore.server，其次 client.properties，最后默认 localhost。
 */
public final class ClientConfig {

    private ClientConfig() {
    }

    public static String serverBaseUrl() {
        String systemProperty = System.getProperty("bookstore.server");
        if (systemProperty != null && !systemProperty.isBlank()) {
            return systemProperty;
        }

        try (InputStream input = ClientConfig.class.getResourceAsStream("/client.properties")) {
            if (input != null) {
                Properties properties = new Properties();
                properties.load(input);
                String value = properties.getProperty("server.baseUrl");
                if (value != null && !value.isBlank()) {
                    return value;
                }
            }
        } catch (IOException ignored) {
            // 使用默认地址。
        }
        return "http://localhost:8080";
    }
}
