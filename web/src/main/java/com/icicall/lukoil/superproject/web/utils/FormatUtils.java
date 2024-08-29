package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.idealfaces.util.DateUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Month;
import java.time.YearMonth;
import java.util.Locale;

public class FormatUtils {
    public static String getLocalizedYearMonth(YearMonth shippingPeriod, Locale locale) {
        String monthName = DateUtils.getFullStandaloneMonthName(Month.of(shippingPeriod.getMonthValue()), locale);
        int year = shippingPeriod.getYear();

        return String.format("%s %d", monthName, year);
    }

    public static String getLocalizedIntervalYearMonth(YearMonth shippingPeriodSince,
                                                       YearMonth shippingPeriodTill,
                                                       Locale locale) {
        return String.format("с_%s_по_%s", getLocalizedYearMonth(shippingPeriodSince, locale),
                getLocalizedYearMonth(shippingPeriodTill, locale));
    }

    public static String formatDecimalValue(String pattern, BigDecimal value) {
        char defaultDecimalSeparator = ',';
        return formatDecimalValue(pattern, defaultDecimalSeparator, value);
    }

    public static String formatDecimalValue(String pattern, char decimalSeparator, BigDecimal value) {
        if (value == null) {
            return "";
        }

        DecimalFormatSymbols dfs = new DecimalFormatSymbols();
        dfs.setGroupingSeparator(' ');
        dfs.setDecimalSeparator(decimalSeparator);

        DecimalFormat decimalFormat = new DecimalFormat(pattern, dfs);

        return decimalFormat.format(value);
    }

    public static String getLocalizedYearMonthPeriod(YearMonth shippingPeriodSince,
                                                     YearMonth shippingPeriodTill,
                                                     Locale locale) {
        return String.format("%s - %s", getLocalizedYearMonth(shippingPeriodSince, locale),
                getLocalizedYearMonth(shippingPeriodTill, locale));
    }
}
