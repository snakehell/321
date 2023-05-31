package com.icicall.lukoil.superproject.parser;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collection;
import java.util.function.Supplier;

@Getter
@AllArgsConstructor
public class UploadConfigurationDto<T extends UploadDocumentContentDto> {
    DataType dataType;
    String name;
    Class<T> dtoClass;
    String charset;
    Supplier<T> newEntitySupplier;
    Collection<UploadConfigurationValueDto> values;
}
