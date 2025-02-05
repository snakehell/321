package com.icicall.lukoil.superproject.domain.main.subsoillicences;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Типы лицензий.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum SubsoilLicenceType {
    /**
     * Недропользование.
     */
    SUBSOIL("1"),

    /**
     * Водопользование.
     */
    WATER("2");

    private static final List<SubsoilLicenceType> VALUES = List.of(values());

    String code;

    public static Optional<SubsoilLicenceType> find(String code) {
        return VALUES.stream()
                .filter(v -> Objects.equals(v.getCode(), code))
                .findAny();
    }
}
