package com.icicall.lukoil.superproject.web.downloadreports;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

@Component
@SessionScope
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PrintedFormHelper {
    final ResourceBundle printedFormBundle;

    public static DateTimeFormatter getDateTimeFormatter() {
        return getDateTimeFormatter(false);
    }

    public static DateTimeFormatter getDateTimeFormatter(boolean isPresentSeconds) {
        return isPresentSeconds
                ? DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm-ss")
                : DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm");
    }

    public String generateFileName(String fileNameTemplateBundleName, List<String> params) {
        String fileNameTemplate = printedFormBundle.getString(fileNameTemplateBundleName);
        return String.format(fileNameTemplate, params.toArray())
                .replace(' ', '_');
    }
}
