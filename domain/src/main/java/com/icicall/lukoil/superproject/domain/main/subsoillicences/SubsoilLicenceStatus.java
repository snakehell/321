package com.icicall.lukoil.superproject.domain.main.subsoillicences;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Статусы активности лицензий.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum SubsoilLicenceStatus {
    /**
     * Действующая.
     */
    ACTIVE("1"),

    /**
     * Приостановлена.
     */
    SUSPENDED("2"),

    /**
     * Завершилась.
     */
    ENDED("3"),

    /**
     * Прекращенная.
     */
    TERMINATED("4"),

    /**
     * Предлагаемая.
     */
    PROPOSED("5"),

    /**
     * Заявленная.
     */
    STATED("6"),

    /**
     * Объект интереса.
     */
    INTEREST_OBJECT("7");

    private static final List<SubsoilLicenceStatus> VALUES = List.of(values());

    String code;

    public static Optional<SubsoilLicenceStatus> find(String code) {
        return VALUES.stream()
                .filter(v -> Objects.equals(v.getCode(), code))
                .findAny();
    }
}
