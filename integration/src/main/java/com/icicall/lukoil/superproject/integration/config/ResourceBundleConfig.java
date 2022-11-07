package com.icicall.lukoil.superproject.integration.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ResourceBundle;

@Configuration
public class ResourceBundleConfig {
    private static final String MESSAGES = "com.icicall.lukoil.superproject.integration.resources.Messages";

    @Bean
    public ResourceBundle messagesBundle() {
        return ResourceBundle.getBundle(MESSAGES);
    }
}
