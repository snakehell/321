package com.icicall.lukoil.superproject.parser;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;

@Getter
@AllArgsConstructor
public class UploadConfigurationValueDto {
    String entityOrder;
    String fieldName;
    String value;
    Placement placement;
    SearchBinding searchBinding;
    Integer index;
    String headerName;
    String regexp;
    Integer regexpCapturingGroup;
    Collection<String> formats;
    boolean required;

    public UploadConfigurationValueDto(String entityOrder,
                                       String fieldName,
                                       Placement placement,
                                       SearchBinding searchBinding,
                                       Integer index) {
        this(entityOrder,
                fieldName,
                null,
                placement,
                searchBinding,
                index,
                null,
                null,
                null,
                Collections.emptyList(),
                true);
    }

    public UploadConfigurationValueDto(String entityOrder,
                                       String fieldName,
                                       Placement placement,
                                       SearchBinding searchBinding,
                                       String value) {
        this(entityOrder,
                fieldName,
                value,
                placement,
                searchBinding,
                null,
                null,
                null,
                null,
                Collections.emptyList(),
                true);
    }

    public enum Placement {
        CONSTANT,
        COLUMNS,
        ROWS
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Getter
    @AllArgsConstructor
    public enum SearchBinding {
        INDEX(EnumSet.of(Placement.COLUMNS)),
        HEADER(EnumSet.of(Placement.COLUMNS)),
        REGEXP(EnumSet.allOf(Placement.class));

        Collection<Placement> placements;
    }
}
