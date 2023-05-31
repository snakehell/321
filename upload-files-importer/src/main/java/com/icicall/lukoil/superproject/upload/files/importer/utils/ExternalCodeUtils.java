package com.icicall.lukoil.superproject.upload.files.importer.utils;

import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.util.Optional;

@UtilityClass
//TODO: refactor data parsers
public class ExternalCodeUtils {
    public Optional<Integer> convertToInteger(String code) {
        return convertToBigDecimal(code)
                .map(BigDecimal::intValue);
    }

    public Optional<BigDecimal> convertToBigDecimal(String code) {
        return Optional.ofNullable(code)
                .map(String::trim)
                .map(BigDecimal::new);
    }
}
