package com.icicall.lukoil.superproject.parser;

import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.lang.reflect.Field;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractParser implements Parser {

    protected <T extends UploadDocumentContentDto> DtoFieldsMapper<T> buildDtoFieldsMapper(
            UploadConfigurationDto<T> uploadConfigurationDto) {
        return new DtoFieldsMapper<>(uploadConfigurationDto);
    }

    protected <T> void setField(@NonNull T object,
                                @NonNull Field field,
                                Object fieldValue) throws IllegalAccessException {
        field.setAccessible(true);
        field.set(object, fieldValue);
    }
}
