package com.icicall.lukoil.superproject.parser.impl;

import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.parser.AbstractParser;
import com.icicall.lukoil.superproject.parser.DtoFieldsMapper;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.commons.io.EndianUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto.Placement.CONSTANT;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class DbfParser extends AbstractParser {
    @Override
    public FileType processedFileType() {
        return FileType.DBF;
    }

    @Override
    public <T extends UploadDocumentContentDto> Result<T> parse(
            byte[] content, Collection<UploadConfigurationDto<T>> uploadConfigurations) {
        Result.Builder<T> resultBuilder = Result.builder();

        try {
            InputStream is = new ByteArrayInputStream(content);
            FileHeader fileHeader = parseFileHeader(is);

            for (UploadConfigurationDto<T> uploadConfiguration : uploadConfigurations) {
                DtoFieldsMapper<T> fieldsMapper = buildDtoFieldsMapper(uploadConfiguration);
                if (isMatchedToParse(fileHeader.getColumnHeaders(), fieldsMapper)) {
                    try {
                        Collection<Constant> constants = fieldsMapper.findSettings(CONSTANT)
                                .map(s -> new Constant(s.getField(), s.getValue()))
                                .collect(Collectors.toList());

                        boolean continueReading = true;
                        do {
                            T entity = uploadConfiguration.getNewEntitySupplier().get();

                            int signByte = is.read();
                            if (signByte == 32) {
                                //empty space - continue parsing
                            } else if (signByte == 42) {
                                //asterisk
                                IOUtils.skipFully(is, fileHeader.getNumBytesInRecord() - 1);
                                continue;
                            } else if (signByte == 26) {
                                //marker for end of dbf file
                                continue;
                            } else if (signByte == -1) {
                                //truncated file
                                break;
                            } else {
                                throw new IllegalStateException(
                                        "Expecting space or asterisk at beginning of record, not:" + signByte);
                            }

                            for (ColumnHeader columnHeader : fileHeader.getColumnHeaders()) {
                                Cell cell = new Cell(columnHeader);
                                continueReading = cell.read(is);

                                Optional<Field> field =
                                        fieldsMapper.findField(columnHeader.getName(uploadConfiguration.getCharset()));

                                if (field.isPresent()) {
                                    setField(entity, field.get(), cell.getString(uploadConfiguration.getCharset()));
                                }
                            }

                            for (Constant constant : constants) {
                                setField(entity, constant.getField(), constant.getValue());
                            }

                            resultBuilder.add(entity);
                        } while (continueReading);

                        resultBuilder.addInfo("Конфигурация загрузки: " + uploadConfiguration.getConfigurationName());
                        resultBuilder.addUploadConfiguration(uploadConfiguration);
                        return resultBuilder.build();
                    } catch (Exception e) {
                        log.error("Конфигурация загрузки failed: " + uploadConfiguration.getConfigurationName());
                        log.error("Exception while parsing file content: ", e);
                    }
                }
            }
            resultBuilder.addSystemError("Не найдена конфигурация для загрузки файла");
        } catch (Exception e) {
            log.error("Exception while parsing file content", e);
            resultBuilder.addSystemError(e.getMessage());
        }

        return resultBuilder.build();
    }

    private <T extends UploadDocumentContentDto> boolean isMatchedToParse(
            Collection<ColumnHeader> headers, DtoFieldsMapper<T> fieldsMapper) {
        val headerNames = headers.stream()
                .map(h -> h.getName(fieldsMapper.getCharset()))
                .collect(Collectors.toList());
        return fieldsMapper.containsAllRequiredHeaders(headerNames);
    }

    private FileHeader parseFileHeader(InputStream is) throws IOException {
        int version = is.read();
        log.info("Try to parse dbf file version: {}", version);

        IOUtils.skipFully(is, 3);
        final int numberOfRecords = EndianUtils.readSwappedInteger(is);
        final short numBytesInHeader = EndianUtils.readSwappedShort(is);
        final short numBytesInRecord = EndianUtils.readSwappedShort(is);

        IOUtils.skipFully(is, 20);

        int numCols = 0;
        List<ColumnHeader> headers = new ArrayList<>();
        int bytesAccountedFor = 0;
        while (true) {
            ColumnHeader colHeader = readColumnHeader(is);
            bytesAccountedFor += colHeader.fieldLength;
            numCols++;
            headers.add(colHeader);
            if (bytesAccountedFor >= numBytesInRecord - 1) {
                break;
            }
        }

        int endOfHeader = is.read();
        if (endOfHeader != 13) {
            throw new IllegalStateException("Expected new line at end of header");
        }
        long totalReadSoFar = 32 + (numCols * 32L) + 1;

        long extraHeaderBytes = numBytesInHeader - totalReadSoFar;
        IOUtils.skipFully(is, extraHeaderBytes);

        return new FileHeader(numBytesInRecord, numberOfRecords, headers);
    }

    private ColumnHeader readColumnHeader(InputStream is) throws IOException {
        byte[] fieldRecord = new byte[32];
        IOUtils.readFully(is, fieldRecord);

        ColumnHeader header = new ColumnHeader();
        byte[] name = new byte[11];
        System.arraycopy(fieldRecord, 0, name, 0, 10);
        header.setName(name);

        int colType = fieldRecord[11] & 0xFF;
        header.setColType(ColumnType.find(colType));

        header.setFieldLength(fieldRecord[16] & 0xFF);
        header.setDecimalCount(fieldRecord[17] & 0xFF);

        return header;
    }

    @Value
    @Getter(AccessLevel.PRIVATE)
    private static class FileHeader {
        short numBytesInRecord;
        int numberOfRecords;
        Collection<ColumnHeader> columnHeaders;
    }

    @Data
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class ColumnHeader {
        byte[] name;
        ColumnType colType;
        int fieldLength;
        int decimalCount;

        public String getName(String charset) {
            return new String(name, Charset.forName(charset)).trim().toUpperCase();
        }
    }

    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class Cell {
        final ColumnType colType;
        final byte[] bytes;

        Cell(ColumnHeader columnHeader) {
            this.colType = columnHeader.getColType();
            this.bytes = new byte[columnHeader.getFieldLength()];
        }

        boolean read(InputStream is) throws IOException {
            int bytesReadLast = IOUtils.read(is, bytes);
            return bytesReadLast > 0;
        }

        String getString(String charset) {
            switch (colType) {
                case C:
                    return new String(bytes, Charset.forName(charset)).trim();
                case D:
                    return getFormattedDate();
                case N:
                default:
                    return new String(bytes, StandardCharsets.US_ASCII).trim();
            }
        }

        private String getFormattedDate() {
            byte[] dateBytes = bytes;
            if (dateBytes.length < 8) {
                return "";
            }
            String year = new String(dateBytes, 0, 4, StandardCharsets.US_ASCII);
            String month = new String(dateBytes, 4, 2, StandardCharsets.US_ASCII);
            String day = new String(dateBytes, 6, 2, StandardCharsets.US_ASCII);
            //test to see that these values make any sense
            for (String s : new String[]{year, month, day}) {
                try {
                    Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    return "";
                }
            }
            return String.format(Locale.ROOT, "%s/%s/%s", month, day, year);
        }
    }

    private enum ColumnType {
        /**
         * Character.
         */
        C,

        /**
         * Date.
         */
        D,

        /**
         * Binary coded decimal numeric.
         */
        N,

        /**
         * Memo.
         */
        M;

        private static final List<ColumnType> VALUES = List.of(values());

        static ColumnType find(int type) {
            return VALUES
                    .stream()
                    .filter(t -> Objects.equals((int) t.name().charAt(0), type))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown dbf column type"));
        }
    }

    @Value
    private static class Constant {
        Field field;
        String value;
    }
}
