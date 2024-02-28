package com.icicall.lukoil.superproject.parser.impl;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.parser.AbstractParser;
import com.icicall.lukoil.superproject.parser.DtoFieldsMapper;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto.Placement;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static java.util.Objects.requireNonNullElse;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public abstract class ExcelPoiParser extends AbstractParser {
    Locale localeRu = new Locale("ru");

    @Override
    public <T extends UploadDocumentContentDto> Result<T> parse(
            byte[] content, Collection<UploadConfigurationDto<T>> uploadConfigurations) {
        Result.Builder<T> resultBuilder = Result.builder();

        try {
            InputStream is = new ByteArrayInputStream(content);
            Workbook workbook = getWorkbook(is);

            for (UploadConfigurationDto<T> uploadConfiguration : uploadConfigurations) {
                boolean fieldsMappingDefine = false;
                try {
                    DtoFieldsMapper<T> fieldsMapper = buildDtoFieldsMapper(uploadConfiguration);

                    for (Sheet sheet : getSheets(workbook, uploadConfiguration.getSheetIndex())) {
                        Iterator<Row> rowIterator = sheet.rowIterator();

                        ParsedDataHelper helper = new ParsedDataHelper();

                        while (rowIterator.hasNext()) {
                            Row row = rowIterator.next();

                            if (helper.isFieldsMappingDefine()) {
                                if (isEmptyRow(row, fieldsMapper)) {
                                    continue;
                                }

                                T entity = uploadConfiguration.getNewEntitySupplier().get();
                                entity.setLineNumber(row.getRowNum() + 1);

                                fieldsMapper.getSettings()
                                        .forEach(s -> {
                                            try {
                                                if (s.getPlacement() == Placement.CONSTANT) {
                                                    setField(entity, s.getField(), s.getValue());
                                                } else if (s.getPlacement() == Placement.ROWS) {
                                                    setField(entity,
                                                            s.getField(),
                                                            helper.getFieldValue(s.getFieldName()));
                                                } else if (s.getPlacement() == Placement.COLUMNS) {
                                                    val cellValue = getStringValue(row.getCell(s.getIndex()),
                                                            s.getFieldType(),
                                                            s.getFormats());
                                                    setField(entity, s.getField(), cellValue);
                                                }
                                            } catch (IllegalAccessException e) {
                                                log.error("Exception while setting entity field: ", e);
                                                resultBuilder.addSystemError("Exception while setting entity field: "
                                                        + s.getField().getName());
                                            }
                                        });
                                resultBuilder.add(entity);
                            } else {
                                boolean foundMapping = tryBuildMapping(row, helper, fieldsMapper);

                                if (foundMapping) {
                                    helper.setFieldsMappingDefine(false);
                                }

                                if (isMatchedToParse(helper, fieldsMapper)) {
                                    helper.getColumnHeaders()
                                            .forEach(h -> fieldsMapper.addIndex(h.getName(), h.getIndex()));
                                    helper.setFieldsMappingDefine(true);
                                    fieldsMappingDefine = true;
                                }
                            }
                        }
                    }

                    if (fieldsMappingDefine) {
                        resultBuilder.addInfo("Конфигурация загрузки: " + uploadConfiguration.getName());
                        return resultBuilder.build();
                    }
                } catch (Exception e) {
                    log.error("Конфигурация загрузки failed: " + uploadConfiguration.getName());
                    log.error("Exception while parsing file content: ", e);
                }
            }
            resultBuilder.addSystemError("Не найдена конфигурация для загрузки файла");
        } catch (Exception e) {
            log.error("Exception while parsing file content: ", e);
            resultBuilder.addSystemError(e.getMessage());
        }

        return resultBuilder.build();
    }

    protected abstract Workbook getWorkbook(InputStream is) throws IOException;

    private List<Sheet> getSheets(Workbook workbook, Integer customizedSheetIndex) {
        if (customizedSheetIndex != null) {
            return List.of(workbook.getSheetAt(customizedSheetIndex));
        }

        return IntStream.range(0, workbook.getNumberOfSheets())
                .filter(i -> !workbook.isSheetHidden(i) && !workbook.isSheetVeryHidden(i))
                .mapToObj(workbook::getSheetAt)
                .collect(Collectors.toList());
    }

    private <T extends UploadDocumentContentDto> boolean tryBuildMapping(Row row,
                                                                         ParsedDataHelper helper,
                                                                         DtoFieldsMapper<T> fieldsMapper) {
        boolean foundMapping = false;

        if (fieldsMapper.isRowsExists()) {
            Collection<FieldValue> rowValues = tryParseRowValues(row, fieldsMapper);
            if (!rowValues.isEmpty()) {
                foundMapping = true;
                helper.addRowValues(rowValues);
            }
        }

        if (fieldsMapper.isColumnsExists()) {
            Collection<ColumnHeader> columnHeaders = tryParseColumnHeaders(row);
            if (!columnHeaders.isEmpty()) {
                foundMapping = true;
                helper.addColumnHeaders(columnHeaders);
            }
        }

        return foundMapping;
    }

    private <T extends UploadDocumentContentDto> Collection<FieldValue> tryParseRowValues(
            Row row, DtoFieldsMapper<T> fieldsMapper) {
        String stringRow = StreamSupport.stream(row.spliterator(), false)
                .map(c -> getStringValue(c, FieldType.STRING, List.of()))
                .filter(StringUtils::hasText)
                .map(String::strip)
                .collect(Collectors.joining(" "));

        return fieldsMapper.findSettings(Placement.ROWS)
                .map(s -> {
                    if (s.getIndex() != null && stringRow.toUpperCase().contains(s.getHeaderName())) {
                        val cellValue = getStringValue(row.getCell(s.getIndex()),
                                s.getFieldType(),
                                s.getFormats());
                        return new FieldValue(s.getFieldName(), cellValue);
                    }

                    if (StringUtils.hasText(s.getRegexp())) {
                        String value = extractText(s.getRegexp(),
                                requireNonNullElse(s.getRegexpCapturingGroup(), 0),
                                stringRow)
                                .orElse(null);
                        if (!s.getFormats().isEmpty()) {
                            value = tryFormatDate(value, s.getFormats());
                        }
                        if (value != null) {
                            return new FieldValue(s.getFieldName(), value);
                        }
                    }

                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private Optional<String> extractText(String pattern, int group, String text) {
        return Optional.of(pattern)
                .map(p -> findInText(pattern, group, text))
                .filter(StringUtils::hasText)
                .map(StringUtils::trimAllWhitespace);
    }

    private String findInText(String pattern, int group, String text) {
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(text);
        if (m.find()) {
            return m.group(group);
        }
        return null;
    }

    private String tryFormatDate(String text, Collection<String> datePatterns) {
        if (StringUtils.hasText(text)) {
            for (String datePattern : datePatterns) {
                try {
                    LocalDate converted = LocalDate.parse(text.strip(),
                            DateTimeFormatter.ofPattern(datePattern).withLocale(localeRu));
                    if (converted != null) {
                        return converted.toString();
                    }
                } catch (Exception e) {
                    log.debug("Wrong date format {} for text {}", datePattern, text);
                }
            }
        }
        return text;
    }

    private Collection<ColumnHeader> tryParseColumnHeaders(Row row) {
        return StreamSupport.stream(row.spliterator(), false)
                .filter(cell -> cell.getCellType() == CellType.STRING)
                .filter(cell -> StringUtils.hasText(cell.getStringCellValue()))
                .map(cell -> new ColumnHeader(cell.getStringCellValue().trim().toUpperCase(), cell.getColumnIndex()))
                .collect(Collectors.toSet());
    }

    private <T extends UploadDocumentContentDto> boolean isMatchedToParse(
            ParsedDataHelper helper, DtoFieldsMapper<T> fieldsMapper) {
        return fieldsMapper.containsAllRequiredHeaders(helper.getAllNames());
    }

    private <T extends UploadDocumentContentDto> boolean isEmptyRow(Row row, DtoFieldsMapper<T> fieldsMapper) {
        return fieldsMapper.getSettings()
                .stream()
                .map(DtoFieldsMapper.Setting::getIndex)
                .filter(Objects::nonNull)
                .map(row::getCell)
                .allMatch(c -> c == null || c.getCellType() == CellType.BLANK);
    }

    private String getStringValue(Cell cell, FieldType fieldType, Collection<String> formats) {
        if (cell == null) {
            return null;
        }

        CellType cellType;
        if (cell.getCellType() == CellType.FORMULA) {
            cellType = cell.getCachedFormulaResultType();
        } else {
            cellType = cell.getCellType();
        }

        if (cellType == CellType.STRING) {
            if (fieldType == FieldType.LOCAL_DATE) {
                return tryFormatDate(cell.getStringCellValue(), formats);
            }
            return cell.getStringCellValue();
        }
        if (cellType == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return Optional.ofNullable(cell.getLocalDateTimeCellValue())
                        .map(LocalDateTime::toLocalDate)
                        .map(LocalDate::toString)
                        .orElse(null);
            }
            double numericValue = cell.getNumericCellValue();
            return NumberToTextConverter.toText(numericValue);
        }
        if (cellType == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        }

        return null;
    }

    @Data
    @RequiredArgsConstructor
    private static class ParsedDataHelper {
        final Collection<FieldValue> rowValues = new ArrayList<>();
        final Collection<ColumnHeader> columnHeaders = new ArrayList<>();

        boolean fieldsMappingDefine = false;

        Set<String> getAllNames() {
            return Stream.concat(rowValues.stream().map(FieldValue::getName),
                        columnHeaders.stream().map(ColumnHeader::getName))
                    .collect(Collectors.toSet());
        }

        String getFieldValue(String name) {
            return rowValues.stream()
                    .filter(v -> Objects.equals(v.getName(), name))
                    .findFirst()
                    .map(FieldValue::getValue)
                    .orElse(null);
        }

        void addRowValues(Collection<FieldValue> rowValues) {
            rowValues.forEach(v -> {
                this.rowValues.removeIf(s -> Objects.equals(s.getName(), v.getName()));
                this.rowValues.add(v);
            });
        }

        void addColumnHeaders(Collection<ColumnHeader> columnHeaders) {
            this.columnHeaders.clear();
            this.columnHeaders.addAll(columnHeaders);
        }
    }

    @Value
    private static class FieldValue {
        String name;
        String value;
    }

    @Value
    private static class ColumnHeader {
        String name;
        int index;
    }
}
