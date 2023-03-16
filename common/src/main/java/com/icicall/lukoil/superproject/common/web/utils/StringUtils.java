package com.icicall.lukoil.superproject.common.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StringUtils {

    private static final String SPACE = " ";

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static String wrapText(CharSequence prefix, CharSequence suffix, CharSequence source) {
        return new StringJoiner("", prefix, suffix)
                .add(source)
                .toString();
    }

    public static String join(CharSequence delimiter, CharSequence... elements) {
        return Arrays.stream(elements)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(delimiter));
    }
}
