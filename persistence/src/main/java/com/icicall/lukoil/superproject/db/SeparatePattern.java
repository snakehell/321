package com.icicall.lukoil.superproject.db;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum SeparatePattern {
    PRINTED_FORM_NEXT_LINE("," + System.getProperty("line.separator")),
    REPORT_NEXT_LINE(", </br>"),
    COMMA(", "),
    REPORT_NEXT_LINE_SEMICOLON("; " + System.lineSeparator()),
    LINE_BREAK("<br/>");

    @Getter
    String pattern;
}
