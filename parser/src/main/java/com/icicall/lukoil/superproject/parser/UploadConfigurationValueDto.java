package com.icicall.lukoil.superproject.parser;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.EnumSet;

@Getter
@AllArgsConstructor
public class UploadConfigurationValueDto {
    String fieldName;
    Placement placement;
    SearchBinding searchBinding;
    Integer index;
    String headerName;
    String regexp;
    Collection<String> formats;

    public enum Placement {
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
