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
    Supplier<T> newEntitySupplier;
    @Getter
    Collection<UploadConfigurationValueDto> values;

    public UploadConfigurationDto(DataType dataType,
                                  String name,
                                  String charset,
                                  Supplier<T> newEntitySupplier,
                                  Collection<UploadConfigurationValueDto> values) {
        this(dataType, name, dataType.getClazz(), charset, newEntitySupplier, values);
    }

    public UploadConfigurationDto(DataType dataType,
                                  String name,
                                  String charset,
                                  Collection<UploadConfigurationValueDto> values) {
        this(dataType, name, charset, dataType.getNewEntitySupplier(), values);
    }
}
