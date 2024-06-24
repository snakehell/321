package com.icicall.lukoil.superproject.integration.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class AsyncConfig {

    @Bean
    public Executor freightExportExecutor() {
        return Executors.newSingleThreadExecutor();
    }

    @Bean
    public Executor paymentAssignmentExportExecutor() {
        return Executors.newSingleThreadExecutor();
    }

    @Bean
    public Executor routeTelegramExportExecutor() {
        return Executors.newSingleThreadExecutor();
    }

    @Bean
    public Executor reconciliationExportExecutor() {
        return Executors.newSingleThreadExecutor();
    }
}
