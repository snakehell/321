package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.Period;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerNameDateValidator {
    List<TankerNameDto> tankerNames;
    TankerNameDto activeTankerName;

    public TankerNameDateValidator(List<TankerNameDto> tankerNames) {
        this.tankerNames = tankerNames.stream()
                .sorted(Comparator.comparing(TankerNameDto::getSinceDate, Comparator.naturalOrder()))
                .collect(Collectors.toList());

        this.activeTankerName = CollectionUtils.lastElement(this.tankerNames);
    }

    public TankerNameDateValidatorResultMessage isValidTankerNameDates() {
        if (CollectionUtils.isEmpty(tankerNames)) {
            return TankerNameDateValidatorResultMessage.buildFailureResult("tankerNamesCannotBeEmpty");
        }

        var activeTankerNameWithNullTillDateResultMessage = checkNullTillDates();
        if (activeTankerNameWithNullTillDateResultMessage.isFailure()) {
            return activeTankerNameWithNullTillDateResultMessage;
        }

        var matchedDates = checkMatchedDates();
        if (matchedDates.isFailure()) {
            return matchedDates;
        }

        var tankerNamesResultMessage = isValidAllTankerNameDates();
        if (tankerNamesResultMessage.isFailure()) {
            return tankerNamesResultMessage;
        }

        var tankerNameDateValidatorResultMessage = checkIfTankerNameDatesOverlaps();
        if (tankerNameDateValidatorResultMessage.isFailure()) {
            return tankerNameDateValidatorResultMessage;
        }

        return TankerNameDateValidatorResultMessage.buildSuccessfulResult();
    }

    private TankerNameDateValidatorResultMessage checkNullTillDates() {
        if (isAnyTankerNameMatchPredicate(tn -> tn.equals(activeTankerName), tn -> tn.getTillDate() != null)) {
            return TankerNameDateValidatorResultMessage.buildFailureResult("invalidActiveTankerNameWithFilledTillDate");
        }

        if (isAnyTankerNameMatchPredicate(tn -> !tn.equals(activeTankerName), tn -> tn.getTillDate() == null)) {
            return TankerNameDateValidatorResultMessage.buildFailureResult("invalidHistoryTankerNameWithNullTillDate");
        }

        return TankerNameDateValidatorResultMessage.buildSuccessfulResult();
    }

    private boolean isAnyTankerNameMatchPredicate(Predicate<TankerNameDto> filterPredicate,
                                                  Predicate<TankerNameDto> matchPredicate) {
        return tankerNames.stream()
                .filter(filterPredicate)
                .anyMatch(matchPredicate);
    }

    /**
     * Метод позволяет проверить есть ли танкерные наименования с одинаковыми.
     * {@link TankerNameDto#getSinceDate() sinceDate} и {@link TankerNameDto#getTillDate() tillDate}
     * @return true, если есть одинаковые {@link TankerNameDto#getSinceDate() sinceDate}
     *         или {@link TankerNameDto#getTillDate() tillDate}<br>
     *         иначе false
     */
    private TankerNameDateValidatorResultMessage checkMatchedDates() {
        if (isPresentMatchedDates(tankerNames, TankerNameDto::getSinceDate)) {
            return TankerNameDateValidatorResultMessage.buildFailureResult("tankerNamesSinceDatesMustBeDifferent");
        }

        if (isPresentMatchedDates(tankerNames, TankerNameDto::getTillDate)) {
            return TankerNameDateValidatorResultMessage.buildFailureResult("tankerNamesTillDatesMustBeDifferent");
        }

        return TankerNameDateValidatorResultMessage.buildSuccessfulResult();
    }

    private boolean isPresentMatchedDates(List<TankerNameDto> tankerNames,
                                          Function<TankerNameDto, LocalDate> dateFunction) {
        return tankerNames.stream()
                .map(dateFunction)
                .distinct()
                .count() != tankerNames.size();
    }

    @SuppressWarnings("all")
    private TankerNameDateValidatorResultMessage isValidAllTankerNameDates() {
        return tankerNames.stream()
                .filter(tn -> !activeTankerName.equals(tn))
                .filter(tn -> !isValidDates(tn))
                .findAny()
                .map(tn -> TankerNameDateValidatorResultMessage.buildFailureResult("invalidTankerNameDates"))
                .orElseGet(TankerNameDateValidatorResultMessage::buildSuccessfulResult);
    }

    private boolean isValidDates(TankerNameDto tankerName) {
        return tankerName.getSinceDate().compareTo(tankerName.getTillDate()) <= 0;
    }

    /**
     * Метод проверяет корректность дат названий танкера рядом друг с другом.
     * @return {@link TankerNameDateValidatorResultMessage} с сообщением ошибки,
     *         если дата танкерного наименования входит в диапазон дат другого танкерного наименования,
     *         либо разница в периодах предыдущего и текущего названия больше одного дня<br>
     *         иначе {@code null}
     */
    private TankerNameDateValidatorResultMessage checkIfTankerNameDatesOverlaps() {
        for (int tankerNameIndex = 1; tankerNameIndex < tankerNames.size(); tankerNameIndex++) {
            var previousTankerName = tankerNames.get(tankerNameIndex - 1);
            var currentTankerName = tankerNames.get(tankerNameIndex);

            if (isOverlapsDates(previousTankerName, currentTankerName)) {
                return TankerNameDateValidatorResultMessage.buildFailureResult("tankerNameDatesOverlapped");
            }
        }

        return TankerNameDateValidatorResultMessage.buildSuccessfulResult();
    }

    /**
     * Метод проверяет 2 случая:<br>
     *  1. Входит ли дата танкерного наименования в диапазон дат другого танкерного наименования;<br>
     *  2. Корректный ли период между двумя названиями танкера;<br>
     * @param previousTankerName предыдущее названия танкера
     * @param currentTankerName текущее название танкера
     * @return {@code true}, если даты не пересекаются и период между
     *         "Дата с" {@code currentTankerName} и "Дата по" {@code previousTankerName} равен 1 дню<br>
     *         иначе {@code false}
     */
    private boolean isOverlapsDates(TankerNameDto previousTankerName, TankerNameDto currentTankerName) {
        var sinceDateCurrentTankerName = currentTankerName.getSinceDate();
        var tillDatePreviousTankerName = previousTankerName.getTillDate();

        return sinceDateCurrentTankerName.compareTo(tillDatePreviousTankerName) <= 0
                || Math.abs(Period.between(tillDatePreviousTankerName, sinceDateCurrentTankerName).getDays()) != 1;
    }
}
