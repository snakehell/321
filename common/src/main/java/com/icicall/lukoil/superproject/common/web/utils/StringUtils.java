package com.icicall.lukoil.superproject.common.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StringUtils {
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
                .map(CharSequence::toString)
                .filter(e -> !e.isBlank())
                .collect(Collectors.joining(delimiter));
    }

    /**
     * Данный метод возвращает true, если все символы являются цифрами. В случае, если содержатся иные
     * знаки ('-', '.', ',') или если строка не содержит ни одного символа(в том числе == null), вернется false.
     */
    public static boolean isNumeric(String value) {
        if (isBlank(value)) {
            return false;
        }
        final int size = value.length();
        for (int i = 0; i < size; i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static List<String> split(String value, @NonNull String regex) {
        if (isBlank(value)) {
            return null;
        }
        return Arrays.stream(value.trim().split(regex))
                .filter(s -> !isBlank(s))
                .map(String::trim)
                .collect(Collectors.toList());
    }
}
