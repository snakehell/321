package com.icicall.lukoil.superproject.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constants {
    public static final int MAX_FILE_SIZE_IN_BYTES = 10 * 1024 * 1024;
    public static final String PRICE_PATTERN = "#,##0.####";
    public static final int CUSTOM_DECLARATION_DEADLINE_IN_MONTHS = 8;
    public static final String LINE_BREAK = "<br/>";
    public static final String LINE_SEPARATOR = System.lineSeparator();
    public static final String COMMA_LINE_SEPARATOR = "," + System.lineSeparator();
    public static final String COMMA_LINE_BREAK = ",<br/>";
    public static final String COMMA = ", ";
    public static final String SEMICOLON = "; ";
    public static final String STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX = "(\\p{Z}|,)";
    public static final String STRING_CASE_INDEPENDENT_MATCHER_PATTERN_REGEX = "(?ui).*%s.*";
    public static final String FILTER_DELIMITER = ",";
    public static final String WHITESPACE = " ";
    public static final String COLON = ": ";
    public static final String ELLIPSIS = "...";
    public static final String ASTERISK = "*";
    public static final long STANDARD_PERIOD_LIMIT = 12;
    public static final long EXTENDED_PERIOD_LIMIT = 13;
}
