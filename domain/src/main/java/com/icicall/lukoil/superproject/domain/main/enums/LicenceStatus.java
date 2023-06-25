package com.icicall.lukoil.superproject.domain.main.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Optional;

/**
 * Статусы активности лицензий.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum LicenceStatus {
    /**
     * Действующая.
     */
    ACTIVE("559272"),

    /**
     * Приостановлена.
     */
    SUSPENDED("559273"),

    /**
     * Завершилась.
     */
    ENDED("6390213"),

    /**
     * Прекращенная.
     */
    TERMINATED("559275"),

    /**
     * Предлагаемая.
     */
    PROPOSED("2187116"),

    /**
     * Заявленная.
     */
    STATED("2187118"),

    /**
     * Объект интереса.
     */
    INTEREST_OBJECT("2187155");

    private static final List<LicenceStatus> VALUES = List.of(values());

    String code;

    public static Optional<LicenceStatus> find(String code) {
        return VALUES.stream()
                .filter(v -> v.getCode().equalsIgnoreCase(code))
                .findAny();
    }
}
