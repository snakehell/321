package com.icicall.lukoil.superproject.common.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.function.Function;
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

    public static String join(@NonNull CharSequence delimiter, @NonNull CharSequence... elements) {
        return join(delimiter, Arrays.asList(elements));
    }

    public static <T> String join(@NonNull CharSequence delimiter, @NonNull List<T> list) {
        return join(delimiter, list, Objects::toString);
    }

    public static <T> String join(@NonNull CharSequence delimiter,
                                  @NonNull List<T> list,
                                  @NonNull Function<T, String> mapper) {
        return list.stream()
                .filter(Objects::nonNull)
                .map(mapper)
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

    public static String strip(String value) {
        if (isBlank(value)) {
            return null;
        }

        return value.strip();
    }

    public static String capitalize(String value) {
        if (isBlank(value)) {
            return value;
        }

        int firstCodepoint = value.codePointAt(0);
        int titledFirstCode = Character.toTitleCase(firstCodepoint);
        if (titledFirstCode == firstCodepoint) {
            return value;
        }

        StringBuilder result = new StringBuilder(value.length());
        result.appendCodePoint(titledFirstCode);

        if (value.length() > 1) {
            result.append(value.substring(1));
        }
        return result.toString();
    }

    public static String firstNonBlank(String primary, String fallback) {
        return !StringUtils.isBlank(primary)
                ? primary
                : fallback;
    }
}
