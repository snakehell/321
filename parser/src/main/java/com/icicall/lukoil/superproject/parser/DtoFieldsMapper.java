package com.icicall.lukoil.superproject.parser;

import com.icicall.lukoil.superproject.common.uploads.FieldType;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationValueDto.SearchBinding;
import lombok.Getter;
import lombok.Value;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

public class DtoFieldsMapper<T extends UploadDocumentContentDto> {
    @Getter
    String charset;
    @Getter
    Collection<Setting> settings;
    Collection<Mapping> mappings;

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
                            .map(v -> new Setting(f, templateField.required(), templateField.type(), v));
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(toList());

        mappings = settings.stream()
                .filter(s -> s.getSearchBinding() == SearchBinding.INDEX)
                .map(s -> new Mapping(s.getField(), null, s.getIndex()))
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

    public void addMapping(String headerName, Integer index) {
        settings.stream()
                .filter(s -> s.getSearchBinding() == SearchBinding.HEADER)
                .filter(s -> Objects.equals(s.getHeaderName(), headerName))
                .findFirst()
                .ifPresent(s -> mappings.add(new Mapping(s.getField(), null, index)));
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
                .filter(Setting::isRequired)
                .map(Setting::getHeaderName)
                .allMatch(headerNames::contains);
    }

    @Value
    private static class Setting {
        Field field;
        boolean required;
        FieldType fieldType;
        SearchBinding searchBinding;
        Integer index;
        String headerName;
        String regexp;
        Collection<String> formats;

        Setting(Field field,
                boolean required,
                FieldType fieldType,
                UploadConfigurationValueDto configurationValue) {
            this.field = field;
            this.required = required;
            this.fieldType = fieldType;
            this.searchBinding = configurationValue.getSearchBinding();
            this.index = configurationValue.getIndex();
            if (StringUtils.hasText(configurationValue.getHeaderName())) {
                this.headerName = configurationValue.getHeaderName().trim().toUpperCase();
            } else {
                this.headerName = null;
            }
            this.regexp = configurationValue.getRegexp();
            this.formats = configurationValue.getFormats();
        }
    }

    @Value
    private static class Mapping {
        Field field;
        Object constant;
        Integer index;
    }
}
