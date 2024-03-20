package com.icicall.lukoil.superproject.parser;

import lombok.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public enum FileType {
    XLSX,
    XLS,
    CSV,
    DBF,
    FPT,
    DOCX,
    RAR,
    TXT;

    private static final Collection<FileType> VALUES = List.of(values());

    public static Optional<FileType> get(@NonNull String name) {
        return VALUES.stream()
                .filter(v -> Objects.equals(v.name(), name.toUpperCase()))
                .findFirst();
    }
}
