package com.icicall.lukoil.superproject.mail.uploader.config;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.List;

/**
 * Параметры конфигурации стороннего сервиса.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class MailUploaderConfigurationProperties {
    /**
     * Фильтр по заголовкам сообщений.
     */
    String searchMessageSubjects;

    String getSearchMessageSubjectsExpression() {
        return "(?i).*?(?:" + searchMessageSubjects.replace(",", "|") + ").*?";
    }

    Collection<String> getSearchMessageSubjectsCollection() {
        return List.of(searchMessageSubjects.split(","));
    }
}
