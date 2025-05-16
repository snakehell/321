package com.icicall.lukoil.superproject.mail.uploader.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class AsyncConfig {

    @Bean
    public Executor messageAttachmentUploadExecutor() {
        return Executors.newSingleThreadExecutor();
    }

    @Bean
    public Executor mailImporterExecutor() {
        return Executors.newSingleThreadExecutor();
    }
}
