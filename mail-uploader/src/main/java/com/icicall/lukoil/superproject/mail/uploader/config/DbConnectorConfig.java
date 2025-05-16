package com.icicall.lukoil.superproject.mail.uploader.config;

import com.icicall.lukoil.superproject.application.uploads.MailUploaderExecutionStatusService;
import com.icicall.lukoil.superproject.mail.uploader.dbconnector.MailUploadService;
import com.icicall.lukoil.superproject.mail.uploader.dbconnector.MailUploaderScheduler;
import com.icicall.lukoil.superproject.mail.uploader.dbconnector.MailsService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties(DbConnectorConfigurationProperties.class)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "icicall.super.mail.integration.db.connector",
        name = "enabled",
        havingValue = "true")
public class DbConnectorConfig {

    @Bean
    public MailUploaderScheduler mailUploaderScheduler(MailUploadService mailUploadService,
                                                       MailsService mailsService,
                                                       MailUploaderExecutionStatusService executionStatusService,
                                                       DbConnectorConfigurationProperties properties) {
        return new MailUploaderScheduler(mailUploadService,
                mailsService,
                executionStatusService,
                properties.getSearchMessageSubjectsExpression());
    }
}
