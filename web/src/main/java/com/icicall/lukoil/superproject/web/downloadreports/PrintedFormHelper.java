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
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    final ResourceBundle printedFormBundle;

    public String generateFileName(String fileNameTemplateBundleName, List<String> params) {
        String fileNameTemplate = printedFormBundle.getString(fileNameTemplateBundleName);
        return String.format(fileNameTemplate, params.toArray())
                .replace(' ', '_');
    }
}
