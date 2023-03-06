package com.icicall.lukoil.superproject.integration.utils;

import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;

@UtilityClass
public class ExternalCodeUtils {
    private static final Collection<String> EMPTY_CODES = List.of("-", "0");

    public boolean isEmpty(String code) {
        return !StringUtils.hasText(code) || EMPTY_CODES.contains(code);
    }

    public String normaliseCode(String code) {
        return isEmpty(code)
                ? null
                : code;
    }
}
