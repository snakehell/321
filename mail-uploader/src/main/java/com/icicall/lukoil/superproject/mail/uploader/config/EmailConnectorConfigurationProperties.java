package com.icicall.lukoil.superproject.mail.uploader.config;

import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Параметры конфигурации стороннего сервиса.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@ConfigurationProperties(prefix = "icicall.super.email.connector")
public class EmailConnectorConfigurationProperties extends MailUploaderConfigurationProperties {
    /**
     * URI почтового сервера.
     */
    String uri;
    /**
     * Порт.
     */
    Integer port;
    /**
     * Папка.
     */
    String folder;
    /**
     * Логин пользователя.
     */
    String username;
    /**
     * Пароль пользователя.
     */
    String password;
}
