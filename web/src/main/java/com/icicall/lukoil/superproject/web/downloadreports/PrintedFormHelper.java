package com.icicall.lukoil.superproject.web.downloadreports;

import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DATE_TIME_PATTERN_FILE_NAME;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@SessionScope
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PrintedFormHelper {
    final ResourceBundle printedFormBundle;

    public static String getFormattedDate() {
        return getFormattedDate(LocalDateTime.now());
    }

    public static String getFormattedDate(LocalDateTime localDateTime) {
        return getDateFormatter(DATE_TIME_PATTERN_FILE_NAME).format(localDateTime);
    }

    public String generateFileName(String fileNameTemplateBundleName, String param) {
        return generateFileName(fileNameTemplateBundleName, List.of(param));
    }

    public String generateFileName(String fileNameTemplateBundleName, List<String> params) {
        String fileNameTemplate = printedFormBundle.getString(fileNameTemplateBundleName);
        return String.format(fileNameTemplate, params.toArray())
                .replace(' ', '_');
    }

    public String getLocalizedYearMonth(YearMonth shippingPeriod, Locale locale) {
        return MessageFormat.format(printedFormBundle.getString("timeMonth"),
                FormatUtils.getLocalizedYearMonth(shippingPeriod, locale));
    }

    public String getLocalizedIntervalYearMonth(YearMonth shippingPeriodSince,
                                                YearMonth shippingPeriodTill,
                                                Locale locale) {
        return MessageFormat.format(printedFormBundle.getString("timeInterval"),
                FormatUtils.getLocalizedYearMonth(shippingPeriodSince, locale),
                FormatUtils.getLocalizedYearMonth(shippingPeriodTill, locale));
    }
}
