package com.icicall.lukoil.superproject.parser.impl;

import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.parser.AbstractParser;
import com.icicall.lukoil.superproject.parser.DtoFieldsMapper;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import lombok.AccessLevel;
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
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public abstract class ExcelPoiParser extends AbstractParser {

    @Override
    public <T extends UploadDocumentContentDto> Result<T> parse(
            byte[] content, Collection<UploadConfigurationDto<T>> uploadConfigurations) {
        Result.Builder<T> resultBuilder = Result.builder();

        try {
            InputStream is = new ByteArrayInputStream(content);
            Workbook workbook = getWorkbook(is);

            for (UploadConfigurationDto<T> uploadConfiguration : uploadConfigurations) {
                DtoFieldsMapper<T> fieldsMapper = buildDtoFieldsMapper(uploadConfiguration);

                Sheet sheet = workbook.getSheetAt(0);
                Iterator<Row> rowIterator = sheet.rowIterator();

                Collection<ColumnHeader> headers;
                boolean fieldsMappingDefine = false;

                while (rowIterator.hasNext()) {
                    Row row = rowIterator.next();

                    if (fieldsMappingDefine) {
                        if (isEmptyRow(row, fieldsMapper)) {
                            continue;
                        }

                        T entity = uploadConfiguration.getNewEntitySupplier().get();
                        entity.setLineNumber(row.getRowNum() + 1);

                        fieldsMapper.getSettings()
                                .stream()
                                .filter(s -> s.getIndex() != null)
                                .forEach(s -> {
                                    try {
                                        setField(entity, s.getField(), getStringValue(row.getCell(s.getIndex())));
                                    } catch (IllegalAccessException e) {
                                        log.error("Exception while setting entity field: ", e);
                                        resultBuilder.addSystemError(
                                                "Exception while setting entity field: " + s.getField().getName());
                                    }
                                });
                        resultBuilder.add(entity);
                    } else {
                        headers = tryParseHeaders(row);

                        if (headers.isEmpty()) {
                            continue;
                        }
                        if (isMatchedToParse(headers, fieldsMapper)) {
                            resultBuilder.addInfo("Конфигурация загрузки: " + uploadConfiguration.getName());

                            headers.forEach(h -> fieldsMapper.addIndex(h.getName(), h.getIndex()));
                            fieldsMappingDefine = true;
                        }
                    }
                }

                if (fieldsMappingDefine) {
                    return resultBuilder.build();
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

    private Collection<ColumnHeader> tryParseHeaders(Row row) {
        return StreamSupport.stream(row.spliterator(), false)
                .filter(cell -> cell.getCellType() == CellType.STRING)
                .filter(cell -> StringUtils.hasText(cell.getStringCellValue()))
                .map(cell -> new ColumnHeader(cell.getStringCellValue().trim().toUpperCase(), cell.getColumnIndex()))
                .collect(Collectors.toSet());
    }

    private <T extends UploadDocumentContentDto> boolean isMatchedToParse(
            Collection<ColumnHeader> headers, DtoFieldsMapper<T> fieldsMapper) {
        val headerNames = headers.stream()
                .map(ColumnHeader::getName)
                .collect(Collectors.toSet());
        return fieldsMapper.containsAllRequiredHeaders(headerNames);
    }

    private <T extends UploadDocumentContentDto> boolean isEmptyRow(Row row, DtoFieldsMapper<T> fieldsMapper) {
        return fieldsMapper.getSettings()
                .stream()
                .map(DtoFieldsMapper.Setting::getIndex)
                .filter(Objects::nonNull)
                .map(row::getCell)
                .allMatch(c -> c == null || c.getCellType() == CellType.BLANK);
    }

    private String getStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return cell.getLocalDateTimeCellValue().toString();
            }
            double numericValue = cell.getNumericCellValue();
            return NumberToTextConverter.toText(numericValue);
        }
        if (cell.getCellType() == CellType.BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        }

        return null;
    }

    @Value
    private static class ColumnHeader {
        String name;
        int index;
    }
}
