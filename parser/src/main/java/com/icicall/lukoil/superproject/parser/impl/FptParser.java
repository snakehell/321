package com.icicall.lukoil.superproject.parser.impl;

import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.parser.AbstractParser;
import com.icicall.lukoil.superproject.parser.DtoFieldsMapper;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class FptParser extends AbstractParser {
    @Override
    public FileType processedFileType() {
        return FileType.FPT;
    }

    @Override
    public <T extends UploadDocumentContentDto> Result<T> parse(
            byte[] content, Collection<UploadConfigurationDto<T>> uploadConfigurations) {
        Result.Builder<T> resultBuilder = Result.builder();

        try {
            final UploadConfigurationDto<T> uploadConfiguration = uploadConfigurations.stream()
                    .findFirst()
                    .get();
            final DtoFieldsMapper<T> fieldsMapper = buildDtoFieldsMapper(uploadConfiguration);

            DataInputStream memoFile = new DataInputStream(new ByteArrayInputStream(content));
            seek(memoFile, 6);

            int size = memoFile.readShort();

            if (size == 0) {
                size = 512;
            }

            final int blockSize = size;

            resultBuilder.addInfo("Конфигурация загрузки: " + uploadConfiguration.getName());

            uploadConfiguration.getValues()
                    .stream()
                    .sorted(Comparator.comparing(UploadConfigurationValueDto::getIndex))
                    .forEach(v -> {
                        int blockStart = blockSize * v.getIndex();
                        try {
                            seek(memoFile, blockStart);
                            byte[] blockData = new byte[blockSize];
                            ByteArrayOutputStream baos = new ByteArrayOutputStream(blockSize);
                            boolean end = false;

                            int itemSize = Integer.MAX_VALUE;
                            boolean firstBlock = true;
                            while (!end) {
                                int endIndex = memoFile.read(blockData);
                                if (endIndex <= 0) {
                                    break;
                                }
                                int initialIndex = 0;
                                if (firstBlock) {
                                    initialIndex = 8;
                                    itemSize = ByteBuffer.wrap(
                                                new byte[]{blockData[4], blockData[5], blockData[6], blockData[7]})
                                            .getInt();

                                    endIndex = Math.min(itemSize + 8, endIndex);
                                }
                                firstBlock = false;
                                for (int i = initialIndex; i < endIndex && baos.size() < itemSize; i++) {
                                    baos.write(blockData[i]);
                                    if (i < endIndex - 2
                                            && blockData[i + 1] == 0x1A
                                            && blockData[i + 2] == 0x1A) {
                                        end = true;
                                        break;
                                    }
                                }
                            }
                            Optional<Field> field = findField(uploadConfiguration, v.getFieldName());

                            if (field.isPresent()) {
                                T entity = uploadConfiguration.getNewEntitySupplier().get();
                                entity.setLineNumber(v.getIndex());
                                setField(entity, field.get(), baos.toString(uploadConfiguration.getCharset()));
                                resultBuilder.add(entity);
                            }
                        } catch (IOException | IllegalAccessException e) {
                            log.error("Exception while parsing file content", e);
                            resultBuilder.addSystemError(e.getMessage());
                        }
                    });
            return resultBuilder.build();
        } catch (Exception e) {
            log.error("Exception while parsing file content", e);
            resultBuilder.addSystemError(e.getMessage());
        }

        return resultBuilder.build();
    }

    private void seek(InputStream inputStream, long pos) throws IOException {
        if (inputStream != null) {
            inputStream.reset();
            skip(inputStream, pos);
        }
    }

    private static void skip(InputStream inputStream, long bytesToSkip) throws IOException {
        if (inputStream != null && bytesToSkip > 0) {
            long skipped = inputStream.skip(bytesToSkip);
            for (long i = skipped; i < bytesToSkip; i++) {
                inputStream.read();
            }
        }
    }

    private Optional<Field> findField(UploadConfigurationDto uploadConfiguration, String fieldName) {
        return Arrays.stream(uploadConfiguration.getDtoClass().getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(TemplateField.class))
                .filter(f -> {
                    TemplateField templateField = f.getAnnotation(TemplateField.class);
                    return Objects.equals(templateField.value(), fieldName);
                })
                .findFirst();
    }
}
