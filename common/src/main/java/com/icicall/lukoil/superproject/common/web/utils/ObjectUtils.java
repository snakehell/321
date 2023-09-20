package com.icicall.lukoil.superproject.common.web.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.function.Function;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ObjectUtils {

    public static <E, T> T extractField(E source, Function<E, T> fieldExtractor) {
        return extractField(source, fieldExtractor, null);
    }

    public static <E, T> T extractField(E source, Function<E, T> fieldExtractor, T defaultObj) {
        if (source == null) {
            return defaultObj;
        }
        return fieldExtractor.apply(source);
    }
}
