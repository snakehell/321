package com.icicall.lukoil.superproject.parser.impl;

import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.parser.AbstractParser;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto.Placement;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto.SearchBinding;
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
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.stream.Collectors.groupingBy;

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

            DataInputStream memoFile = new DataInputStream(new ByteArrayInputStream(content));
            seek(memoFile, 6);

            int size = memoFile.readShort();

            if (size == 0) {
                size = 512;
            }

            final int blockSize = size;

            resultBuilder.addInfo("Конфигурация загрузки: " + uploadConfiguration.getConfigurationName());
            resultBuilder.addUploadConfiguration(uploadConfiguration);

            uploadConfiguration.getValues()
                    .stream()
                    .collect(groupingBy(v -> Optional.ofNullable(v.getEntityOrder())))
                    .values()
                    .stream()
                    .sorted(comparing(this::findIndex, nullsLast(naturalOrder())))
                    .forEach(v -> {
                        T entity = uploadConfiguration.getNewEntitySupplier().get();
                        boolean filled = false;

                        try {
                            Optional<UploadConfigurationValueDto> indexConfigValue = findIndexConfigValue(v);

                            if (indexConfigValue.isPresent()) {
                                UploadConfigurationValueDto config = indexConfigValue.get();

                                int blockStart = blockSize * config.getIndex();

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
                                Optional<Field> field = findField(uploadConfiguration, config.getFieldName());

                                if (field.isPresent()) {
                                    entity.setLineNumber(config.getIndex());
                                    setField(entity,
                                            field.get(),
                                            ParserUtils.cleanUp(baos.toString(uploadConfiguration.getCharset())));
                                    filled = true;
                                }
                            }

                            List<UploadConfigurationValueDto> constants = findValues(v, null, Placement.CONSTANT)
                                    .collect(Collectors.toList());

                            for (UploadConfigurationValueDto config : constants) {
                                Optional<Field> field = findField(uploadConfiguration, config.getFieldName());

                                if (field.isPresent()) {
                                    setField(entity, field.get(), config.getValue());
                                    filled = true;
                                }
                            }

                            if (filled) {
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

    private Integer findIndex(Collection<UploadConfigurationValueDto> values) {
        return findIndexConfigValue(values)
                .map(UploadConfigurationValueDto::getIndex)
                .orElse(null);
    }

    private Optional<UploadConfigurationValueDto> findIndexConfigValue(Collection<UploadConfigurationValueDto> values) {
        return findValues(values, SearchBinding.INDEX, Placement.ROWS)
                .findFirst();
    }

    private Stream<UploadConfigurationValueDto> findValues(Collection<UploadConfigurationValueDto> values,
                                                           SearchBinding searchBinding,
                                                           Placement placement) {
        return values.stream()
                .filter(v -> (searchBinding == null || v.getSearchBinding() == searchBinding)
                        && (placement == null || v.getPlacement() == placement));
    }
}
