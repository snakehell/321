package com.icicall.lukoil.superproject.web.validators;

import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.function.BiPredicate;

@UtilityClass
public class PeriodValidator {

    public String isAfter(LocalDate sinceDate, LocalDate tillDate) {
        return isPeriodNotValid(sinceDate, tillDate, LocalDate::isAfter)
                ? "invalidSinceDateAfterTill"
                : null;
    }

    public String isAfter(YearMonth sincePeriod, YearMonth tillPeriod) {
        return isPeriodNotValid(sincePeriod, tillPeriod, YearMonth::isAfter)
                ? "sincePeriodAfterTillPeriod"
                : null;
    }

    public String isBefore(LocalDate tillDate, LocalDate sinceDate) {
        return isPeriodNotValid(tillDate, sinceDate, LocalDate::isBefore)
                ? "invalidTillDateBeforeSince"
                : null;
    }

    public String isPeriodWithinYear(YearMonth sincePeriod, YearMonth tillPeriod) {
        return isPeriodWithinYear(sincePeriod, tillPeriod, "periodCannotBeMoreThanYear");
    }

    public String isPeriodWithinYear(YearMonth sincePeriod,
                                     YearMonth tillPeriod,
                                     ShippingPeriodType periodType,
                                     @NonNull String message) {
        return periodType == ShippingPeriodType.PERIOD
                ? isPeriodWithinYear(sincePeriod, tillPeriod, message)
                : null;
    }

    public String isPeriodWithinYear(YearMonth sincePeriod,
                                     YearMonth tillPeriod,
                                     @NonNull String message) {
        return isPeriodNotValid(sincePeriod, tillPeriod, (s, t) -> ChronoUnit.MONTHS.between(s, t) > 11)
                ? message
                : null;
    }

    private <T> boolean isPeriodNotValid(T validatedPeriod,
                                         T referencePeriod,
                                         BiPredicate<T, T> validator) {
        return validatedPeriod != null && referencePeriod != null && validator.test(validatedPeriod, referencePeriod);
    }
}
