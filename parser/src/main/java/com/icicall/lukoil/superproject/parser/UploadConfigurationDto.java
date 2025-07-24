package com.icicall.lukoil.superproject.parser;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Supplier;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UploadConfigurationDto<T extends UploadDocumentContentDto> implements Identifiable<UUID> {
    DataType dataType;

    @Getter
    @EqualsAndHashCode.Include
    UUID id;
    @Getter
    String name;
    @Getter
    String displayName;
    @Getter
    Class<T> dtoClass;
    @Getter
    String charset;
    @Getter
    Integer sheetIndex;
    @Getter
    String sheetName;
    @Getter
    boolean includeHiddenSheets;
    @Getter
    Supplier<T> newEntitySupplier;
    @Getter
    Collection<UploadConfigurationValueDto> values;

    public UploadConfigurationDto(DataType dataType,
                                  UUID id,
                                  String name,
                                  String displayName,
                                  String charset,
                                  Integer sheetIndex,
                                  String sheetName,
                                  boolean includeHiddenSheets,
                                  Supplier<T> newEntitySupplier,
                                  Collection<UploadConfigurationValueDto> values) {
        this(dataType,
                id,
                name,
                displayName,
                dataType.getClazz(),
                charset,
                sheetIndex,
                sheetName,
                includeHiddenSheets,
                newEntitySupplier,
                values);
    }

    public UploadConfigurationDto(DataType dataType,
                                  UUID id,
                                  String name,
                                  String displayName,
                                  String charset,
                                  Integer sheetIndex,
                                  String sheetName,
                                  Boolean includeHiddenSheets,
                                  Collection<UploadConfigurationValueDto> values) {
        this(dataType,
                id,
                name,
                displayName,
                charset,
                sheetIndex,
                sheetName,
                Boolean.TRUE.equals(includeHiddenSheets),
                dataType.getNewEntitySupplier(),
                values);
    }

    public String getConfigurationName() {
        if (StringUtils.hasText(displayName)) {
            return displayName;
        }
        return name;
    }
}
