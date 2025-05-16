package com.icicall.lukoil.superproject.mail.uploader.config;

import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Параметры конфигурации БД сервиса.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@ConfigurationProperties(prefix = "icicall.super.db.connector")
public class DbConnectorConfigurationProperties extends MailUploaderConfigurationProperties {
}
