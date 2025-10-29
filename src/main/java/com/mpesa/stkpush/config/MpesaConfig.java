package com.mpesa.stkpush.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "mpesa")
@Data
public class MpesaConfig {

    private Api api;
    private Consumer consumer;
    private String passkey;
    private String shortcode;
    private Callback callback;

    @Data
    public static class Api {
        private String baseUrl;
    }

    @Data
    public static class Consumer {
        private String key;
        private String secret;
    }

    @Data
    public static class Callback {
        private String baseUrl;
    }
}
