package com.icicall.lukoil.superproject.domain.main.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Типы транспортировки.
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum TransportationType {
    RAILWAY(List.of("J", "JN")),
    AUTO(List.of("A")),
    PIPE(List.of("T", "TNP", "G")),
    WATER(List.of("V")),
    TANK(List.of("X"));

    Collection<String> knotePrefixes;

    private static final Collection<TransportationType> VALUES = List.of(values());

    public static Optional<TransportationType> findByKnote(@NonNull String knote) {
        return VALUES.stream()
                .flatMap(transportationType -> transportationType.getKnotePrefixes()
                        .stream()
                        .filter(prefix -> StringUtils.startsWithIgnoreCase(knote, prefix))
                        .map(prefix -> transportationType))
                .findAny();
    }
}
