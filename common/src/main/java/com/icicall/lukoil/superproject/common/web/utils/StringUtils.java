package com.icicall.lukoil.superproject.common.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.StringJoiner;
import java.util.stream.Collectors;

import static org.springframework.util.StringUtils.hasText;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StringUtils {
    public static boolean isNotBlank(String value) {
        return hasText(value);
    }

    public static String wrapText(CharSequence prefix, CharSequence suffix, CharSequence source) {
        return new StringJoiner("", prefix, suffix)
                .add(source)
                .toString();
    }

    public static String join(CharSequence delimiter, CharSequence... elements) {
        return Arrays.stream(elements)
                .filter(e -> isNotBlank(String.valueOf(e)))
                .collect(Collectors.joining(delimiter));
    }
}
