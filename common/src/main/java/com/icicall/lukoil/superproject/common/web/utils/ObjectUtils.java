package com.icicall.lukoil.superproject.common.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.function.Function;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ObjectUtils {

    public static <E, T> T extractField(E source, Function<E, T> fieldExtractor) {
        if (source == null) {
            return null;
        }
        return fieldExtractor.apply(source);
    }

    public static <E> String emptyStringIfNull(E source, Function<E, String> fieldExtractor) {
        if (source == null) {
            return "";
        }

        return fieldExtractor.apply(source);
    }
}
