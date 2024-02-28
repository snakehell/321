package com.icicall.lukoil.superproject.parser;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collection;
import java.util.function.Supplier;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UploadConfigurationDto<T extends UploadDocumentContentDto> {
    DataType dataType;

    @Getter
    String name;
    @Getter
    Class<T> dtoClass;
    @Getter
    String charset;
    @Getter
    Integer sheetIndex;
    @Getter
    Supplier<T> newEntitySupplier;
    @Getter
    Collection<UploadConfigurationValueDto> values;

    public UploadConfigurationDto(DataType dataType,
                                  String name,
                                  String charset,
                                  Integer sheetIndex,
                                  Supplier<T> newEntitySupplier,
                                  Collection<UploadConfigurationValueDto> values) {
        this(dataType, name, dataType.getClazz(), charset, sheetIndex, newEntitySupplier, values);
    }

    public UploadConfigurationDto(DataType dataType,
                                  String name,
                                  String charset,
                                  Integer sheetIndex,
                                  Collection<UploadConfigurationValueDto> values) {
        this(dataType, name, charset, sheetIndex, dataType.getNewEntitySupplier(), values);
    }
}
