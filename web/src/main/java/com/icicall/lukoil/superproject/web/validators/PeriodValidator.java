package com.icicall.lukoil.superproject.web.validators;

import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.function.BiPredicate;

@UtilityClass
public class PeriodValidator {

    public boolean isSinceAfterTill(LocalDate sinceDate, LocalDate tillDate) {
        return isPeriodNotValid(sinceDate, tillDate, LocalDate::isAfter);
    }

    public boolean isSinceAfterTill(YearMonth sincePeriod, YearMonth tillPeriod) {
        return isPeriodNotValid(sincePeriod, tillPeriod, YearMonth::isAfter);
    }

    public boolean isExceedsMaxMonths(YearMonth sincePeriod,
                                      YearMonth tillPeriod,
                                      long months) {

        return isPeriodNotValid(sincePeriod, tillPeriod, (s, t) -> ChronoUnit.MONTHS.between(s, t) >= months);
    }

    private <T> boolean isPeriodNotValid(T validatedPeriod,
                                         T referencePeriod,
                                         BiPredicate<T, T> validator) {
        return validatedPeriod != null && referencePeriod != null && validator.test(validatedPeriod, referencePeriod);
    }
}
