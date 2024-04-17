package com.icicall.lukoil.superproject.common.tankers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class TankerNameByDateMatcher {
    public static <T> Optional<T> findByDate(List<T> tankerNames,
                                             Function<T, LocalDate> sinceDateMap,
                                             Function<T, LocalDate> tillDateMap,
                                             LocalDate date) {
        return tankerNames.stream()
                .filter(tn -> date.compareTo(sinceDateMap.apply(tn)) >= 0
                        && (tillDateMap.apply(tn) == null || date.compareTo(tillDateMap.apply(tn)) <= 0))
                .findAny();
    }
}
