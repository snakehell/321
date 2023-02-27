package com.icicall.lukoil.superproject.domain.main.contracts;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Optional;

/**
 * Каналы сбыта (Справочник ИСУ Лукойл?).
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Getter
public enum DistributionChannel {
    /**
     * 00 Общий канал сбыта.
     */
    COMMON("00"),

    /**
     * 11 ВнРын: Внутригрупповая реализация.
     */
    DOMESTIC_GROUP_SALES("11"),

    /**
     * 12 ВнРын: Третьи лица прочие.
     */
    DOMESTIC_THIRD_PARTY_OTHER("12"),

    /**
     * 13 ВнРын: Третьи лица подрядчики.
     */
    DOMESTIC_THIRD_PARTY_CONTRACTORS("13"),

    /**
     * 21 Экспорт: Внутригрупповая реализация.
     */
    EXPORT_GROUP_SALES("21"),

    /**
     * 22 Экспорт: Третьи лица прочие.
     */
    EXPORT_THIRD_PARTY_OTHER("22"),

    /**
     * 99 Перемещение/списание.
     */
    MOVING_WRITE_OFF("99");

    private static final List<DistributionChannel> VALUES = List.of(values());

    String code;

    public static Optional<DistributionChannel> find(String code) {
        return VALUES.stream()
                .filter(v -> v.getCode().equalsIgnoreCase(code))
                .findAny();
    }
}
