package com.icicall.lukoil.superproject.integration.utils;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@SuppressWarnings({"SpellCheckingInspection"})
public enum KnotePrefix {
    TNP(CargoType.OIL_PRODUCT, TransportationType.PIPE),
    T(CargoType.OIL, TransportationType.PIPE),
    G(CargoType.GAS_CONDENSATE, TransportationType.PIPE),
    J(null, TransportationType.RAILWAY),
    JN(null, TransportationType.RAILWAY),
    A(null, TransportationType.AUTO),
    V(null, TransportationType.WATER),
    X(null, TransportationType.TANK);

    CargoType cargoType;
    TransportationType transportationType;

    public static Optional<KnotePrefix> findByKnote(String knote) {
        return extractPrefix(knote)
                .flatMap(KnotePrefix::findByPrefix);
    }

    private static Optional<String> extractPrefix(String knote) {
        return Optional.ofNullable(knote)
                .map(k -> Pattern.compile("^(\\D+)").matcher(k))
                .filter(Matcher::find)
                .map(matcher -> matcher.group(1));
    }

    private static Optional<KnotePrefix> findByPrefix(String prefix) {
        return Arrays.stream(values())
                .filter(knote -> prefix.equalsIgnoreCase(knote.name()))
                .findAny();
    }
}
