package com.icicall.lukoil.superproject.mail.config;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Collection;
import java.util.List;

/**
 * Параметры конфигурации стороннего сервиса.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@ConfigurationProperties(prefix = "icicall.super.mail.connection")
public class MailConnectionConfigurationProperties {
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
    /**
     * Фильтр по заголовкам сообщений.
     */
    String searchMessageSubjects;

    String getSearchMessageSubjectsExpression() {
        return "'(?i).*?(?:" + searchMessageSubjects.replace(",", "|") + ").*?'";
    }

    Collection<String> getSearchMessageSubjectsCollection() {
        return List.of(searchMessageSubjects.split(","));
    }
}
