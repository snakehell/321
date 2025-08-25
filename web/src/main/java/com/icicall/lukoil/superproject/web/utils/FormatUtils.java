package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.idealfaces.util.DateUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Month;
import java.time.YearMonth;
import java.util.Locale;
import java.util.ResourceBundle;

import static java.time.temporal.IsoFields.QUARTER_OF_YEAR;

public class FormatUtils {
    public static String getLocalizedYearMonth(YearMonth shippingPeriod, Locale locale) {
        String monthName = DateUtils.getFullStandaloneMonthName(Month.of(shippingPeriod.getMonthValue()), locale);
        int year = shippingPeriod.getYear();

        return String.format("%s %d", monthName, year);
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

    public static String getLocalizedPeriod(YearMonth shippingPeriodSince,
                                            YearMonth shippingPeriodTill,
                                            Locale locale) {
        return String.format("%s - %s", getLocalizedYearMonth(shippingPeriodSince, locale),
                getLocalizedYearMonth(shippingPeriodTill, locale));
    }

    public static String buildQuarterLabel(Month month, ResourceBundle bundle) {
        ResourceBundle romanNumeralsBundle =
                ResourceBundle.getBundle("com.icicall.lukoil.superproject.common.RomanNumerals");
        int quarterOfTheYear = month.get(QUARTER_OF_YEAR);

        return romanNumeralsBundle.getString(String.valueOf(quarterOfTheYear))
                + " "
                + bundle.getString("quarter");
    }
}
