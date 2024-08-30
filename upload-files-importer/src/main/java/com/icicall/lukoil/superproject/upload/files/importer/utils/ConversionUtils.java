package com.icicall.lukoil.superproject.upload.files.importer.utils;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@UtilityClass
//TODO: refactor data parsers
public class ConversionUtils {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    public static BigDecimal THOUSAND = new BigDecimal(1000);
    public static BigDecimal HUNDRED = new BigDecimal(100);

    public Optional<Integer> convertToInteger(String code) {
        return convertToBigDecimal(code)
                .map(BigDecimal::intValue);
    }

    public Integer convertToExistInteger(String code) {
        return convertToInteger(code).get();
    }

    public Optional<BigDecimal> convertToBigDecimal(String code) {
        try {
            return Optional.ofNullable(code)
                    .filter(StringUtils::hasText)
                    .map(String::trim)
                    .map(BigDecimal::new);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public BigDecimal convertToExistBigDecimal(String code) {
        return convertToBigDecimal(code).get();
    }

    public Optional<LocalDate> convertToLocalDate(String code, DateTimeFormatter dateFormatter) {
        return Optional.ofNullable(code)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .map(d -> LocalDate.parse(d, dateFormatter));
    }

    public LocalDate convertToExistLocalDate(String code, DateTimeFormatter dateFormatter) {
        return convertToLocalDate(code, dateFormatter).get();
    }

    public String trimLeadingZeros(String code) {
        if (code == null || code.isEmpty()) {
            return code;
        }
        return code.replaceAll("^[0]+", "");
    }

    public UploadDocumentDto convertToUploadDocument(@NotNull String text) {
        return convertToUploadDocument(text, StandardCharsets.UTF_8);
    }

    public UploadDocumentDto convertToUploadDocument(@NotNull String text, @NotNull Charset charset) {
        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(UUID.randomUUID())
                .contentType("text/plain")
                .state(UploadDocumentState.CREATED)
                .build();

        return UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(text.getBytes(charset))
                .build();
    }

    public LocalDate convertUploadedToDate(String date) {
        if (StringUtils.hasText(date)) {
            LocalDate parsed = tryDbfDateParse(date);
            if (parsed == null) {
                parsed = tryExcelDateParse(date);
            }
            return parsed;
        }
        return null;
    }

    private LocalDate tryDbfDateParse(String date) {
        try {
            return convertToLocalDate(date, DATE_FORMATTER).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDate tryExcelDateParse(String date) {
        try {
            return LocalDate.parse(date);
        } catch (Exception e) {
            return null;
        }
    }

    public String cleanUp(String source) {
        if (StringUtils.hasText(source)) {
            return source.strip()
                    .replaceAll("\u0000", "");
        } else {
            return null;
        }
    }
}
