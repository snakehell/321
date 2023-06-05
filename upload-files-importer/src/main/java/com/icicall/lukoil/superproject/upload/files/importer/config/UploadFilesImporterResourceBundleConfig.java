package com.icicall.lukoil.superproject.upload.files.importer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ResourceBundle;

@Configuration
public class UploadFilesImporterResourceBundleConfig {

    @Bean
    public ResourceBundle filesImporterMessagesBundle() {
        final String messages = "com.icicall.lukoil.superproject.upload.files.importer.Messages";
        return ResourceBundle.getBundle(messages);
    }
}
