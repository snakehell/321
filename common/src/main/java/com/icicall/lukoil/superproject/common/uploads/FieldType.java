package com.icicall.lukoil.superproject.common.uploads;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum FieldType {
    INTEGER(List.of()),
    BIG_DECIMAL(List.of()),
    LOCAL_DATE(List.of("yyyy-MM-dd", "dd.MM.yyyy", "dd/MM/yyyy")),
    STRING(List.of());

    @Getter
    Collection<String> defaultFormats;
}
