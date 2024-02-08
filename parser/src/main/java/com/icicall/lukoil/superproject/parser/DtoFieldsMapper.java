package com.icicall.lukoil.superproject.parser;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto.Placement;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto.SearchBinding;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

public class DtoFieldsMapper<T extends UploadDocumentContentDto> {
    @Getter
    String charset;
    @Getter
    Collection<Setting> settings;

    DtoFieldsMapper(UploadConfigurationDto<T> uploadConfiguration) {
        charset = uploadConfiguration.getCharset();
        settings = Arrays.stream(uploadConfiguration.getDtoClass().getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(TemplateField.class))
                .map(f -> {
                    TemplateField templateField = f.getAnnotation(TemplateField.class);
                    return uploadConfiguration.getValues()
                            .stream()
                            .filter(v -> Objects.equals(templateField.value(), v.getFieldName()))
                            .findFirst()
                            .map(v -> new Setting(f, templateField.type(), v));
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(toList());
    }

    public boolean isRegexpExists() {
        return settings.stream()
                .anyMatch(s -> s.getSearchBinding() == SearchBinding.REGEXP);
    }

    public boolean needHeaderMapping() {
        return settings.stream()
                .anyMatch(s -> s.getSearchBinding() == SearchBinding.HEADER);
    }

    public boolean isRowsExists() {
        return settings.stream()
                .anyMatch(s -> s.getPlacement() == Placement.ROWS);
    }

    public boolean isColumnsExists() {
        return settings.stream()
                .anyMatch(s -> s.getPlacement() == Placement.COLUMNS);
    }

    public void addIndex(String headerName, Integer index) {
        settings.stream()
                .filter(s -> s.getSearchBinding() == SearchBinding.HEADER)
                .filter(s -> Objects.equals(s.getHeaderName(), headerName))
                .findFirst()
                .ifPresent(s -> s.addMapping(index));
    }

    public Optional<Field> findField(String headerName) {
        return settings.stream()
                .filter(s -> Objects.equals(headerName, s.getHeaderName()))
                .map(Setting::getField)
                .findFirst();
    }

    //TODO: fix
    public boolean containsAllRequiredHeaders(Collection<String> headerNames) {
        return settings.stream()
                .filter(s -> s.getPlacement() != Placement.CONSTANT)
                .filter(Setting::isRequired)
                .map(Setting::getHeaderName)
                .filter(StringUtils::hasText)
                .map(String::toUpperCase)
                .allMatch(headerNames::contains);
    }

    public Stream<Setting> findSettings(Placement placement) {
        return settings.stream()
                .filter(s -> s.getPlacement() == placement);
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Setting {
        final Field field;
        final String fieldName;
        final boolean required;
        final FieldType fieldType;
        final Placement placement;
        final SearchBinding searchBinding;
        final String value;
        final String headerName;
        final String regexp;
        final Integer regexpCapturingGroup;
        final Collection<String> formats;
        Integer index;

        Setting(Field field,
                FieldType fieldType,
                UploadConfigurationValueDto configurationValue) {
            this.field = field;
            this.fieldName = configurationValue.getFieldName();
            this.required = configurationValue.isRequired();
            this.fieldType = fieldType;
            this.placement = configurationValue.getPlacement();
            this.searchBinding = configurationValue.getSearchBinding();
            this.value = configurationValue.getValue();
            this.index = configurationValue.getIndex();
            if (StringUtils.hasText(configurationValue.getHeaderName())) {
                this.headerName = configurationValue.getHeaderName().trim().toUpperCase();
            } else {
                this.headerName = null;
            }
            this.regexp = configurationValue.getRegexp();
            this.regexpCapturingGroup = configurationValue.getRegexpCapturingGroup();
            this.formats = new HashSet<>(fieldType.getDefaultFormats());

            if (!CollectionUtils.isEmpty(configurationValue.getFormats())) {
                this.formats.addAll(configurationValue.getFormats());
            }
        }

        void addMapping(Integer index) {
            this.index = index;
        }
    }
}
