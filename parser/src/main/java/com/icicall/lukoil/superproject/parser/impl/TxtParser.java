package com.icicall.lukoil.superproject.parser.impl;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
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
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Locale;

import static java.util.Objects.requireNonNullElse;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TxtParser extends AbstractParser {
    Locale localeRu = new Locale("ru");

    @Override
    public FileType processedFileType() {
        return FileType.TXT;
    }

    @Override
    public <T extends UploadDocumentContentDto> Result<T> parse(
            byte[] content, Collection<UploadConfigurationDto<T>> uploadConfigurations) {
        Result.Builder<T> resultBuilder = Result.builder();

        try {
            final UploadConfigurationDto<T> uploadConfiguration = uploadConfigurations.stream()
                    .findFirst()
                    .get();
            resultBuilder.addInfo("Конфигурация загрузки: " + uploadConfiguration.getConfigurationName());
            resultBuilder.addUploadConfiguration(uploadConfiguration);

            String text = new String(content, uploadConfiguration.getCharset());
            T entity = uploadConfiguration.getNewEntitySupplier().get();
            entity.setLineNumber(1);

            DtoFieldsMapper<T> fieldsMapper = buildDtoFieldsMapper(uploadConfiguration);

            fieldsMapper.getSettings()
                    .forEach(s -> {
                        try {
                            if (s.getPlacement() == UploadConfigurationValueDto.Placement.CONSTANT) {
                                setField(entity, s.getField(), s.getValue());
                            } else if (StringUtils.hasText(s.getRegexp())) {
                                String value = ParserUtils.extractText(s.getRegexp(),
                                        requireNonNullElse(s.getRegexpCapturingGroup(), 0),
                                        text)
                                        .orElse(null);
                                if (s.getFieldType() == FieldType.LOCAL_DATE) {
                                    value = ParserUtils.tryFormatDate(value, s.getFormats(), localeRu);
                                }
                                setField(entity, s.getField(), value);
                            } else {
                                setField(entity, s.getField(), text);
                            }
                        } catch (IllegalAccessException e) {
                            log.error("Exception while setting entity field: ", e);
                            resultBuilder.addSystemError("Exception while setting entity field: "
                                    + s.getField().getName());
                        }
                    });
            resultBuilder.add(entity);
            return resultBuilder.build();
        } catch (Exception e) {
            log.error("Exception while parsing file content", e);
            resultBuilder.addSystemError(e.getMessage());
        }

        return resultBuilder.build();
    }
}
