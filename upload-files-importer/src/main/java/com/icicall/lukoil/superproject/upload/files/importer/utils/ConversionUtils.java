package com.icicall.lukoil.superproject.upload.files.importer.utils;

import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@UtilityClass
//TODO: refactor data parsers
public class ConversionUtils {
    public static BigDecimal THOUSAND = new BigDecimal(1000);

    public Optional<Integer> convertToInteger(String code) {
        return convertToBigDecimal(code)
                .map(BigDecimal::intValue);
    }

    public Integer convertToExistInteger(String code) {
        return convertToInteger(code).get();
    }

    public Optional<BigDecimal> convertToBigDecimal(String code) {
        return Optional.ofNullable(code)
                .map(String::trim)
                .map(BigDecimal::new);
    }

    public BigDecimal convertToExistBigDecimal(String code) {
        return convertToBigDecimal(code).get();
    }

    public Optional<LocalDate> convertToLocalDate(String code, DateTimeFormatter dateFormatter) {
        return Optional.ofNullable(code)
                .map(String::trim)
                .map(d -> LocalDate.parse(d, dateFormatter));
    }

    public LocalDate convertToExistLocalDate(String code, DateTimeFormatter dateFormatter) {
        return convertToLocalDate(code, dateFormatter).get();
    }
}
