package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TankerNameDateValidatorTest {

    // EMPTY TANKER NAMES LIST VALIDATION
    @Test
    public void givenEmptyTankerNames_whenValidate_thenReturnError() {
        // Given
        var validatorWithEmptyTankerNames =
                TankerNameDateValidatorTestHelper.getTankerNameDateValidator(Collections.emptyList());
        var errorMsg = "tankerNamesCannotBeEmpty";

        // When
        var validTankerNameDates = validatorWithEmptyTankerNames.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    // SINGLE TANKER NAME VALIDATION
    @Test
    public void givenValidSingleTankerName_whenValidate_thenReturnSuccessStatus() {
        // Given
        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var tankerNames = TankerNameDateValidatorTestHelper.getSingleTankerNames(date, date);
        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    @Test
    public void givenValidSingleTankerNameWithoutTillDate_whenValidate_thenReturnSuccessStatus() {
        // Given
        var sinceDate = TankerNameDateValidatorTestHelper.getCurrentDay();

        var tankerNames = TankerNameDateValidatorTestHelper.getSingleTankerNames(sinceDate, null);
        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    @Test
    public void givenSingleTankerNameWithInvalidDates_whenValidate_thenReturnError() {
        // Given
        var sinceDate = TankerNameDateValidatorTestHelper.getCurrentDay();
        var tillDate = sinceDate.minusDays(1);

        var tankerNames = TankerNameDateValidatorTestHelper.getSingleTankerNames(sinceDate, tillDate);
        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);
        var errorMsg = "invalidTankerNameDates";

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    // ACTIVE TANKER NAME VALIDATION
    @Test
    public void givenTankerNamesWhereActiveOldAndTillDateNotNull_whenValidate_thenReturnSuccessStatus() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    @Test
    public void givenTankerNamesWhereActiveOldAndTillDateNull_whenValidate_thenReturnError() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var activeTankerName = TankerNameDateValidatorTestHelper.getActiveTankerName(tankerNames);
        activeTankerName.setTillDate(null);

        String errorMsg = "invalidActiveTankerNameWithNullTillDate";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    @Test
    public void givenTankerNamesWhereActiveLastAndTillDateNull_whenValidate_thenReturnSuccessStatus() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var activeTankerName = TankerNameDateValidatorTestHelper.getActiveTankerName(tankerNames);
        activeTankerName.setSinceDate(LocalDate.now().plusDays(3));
        activeTankerName.setTillDate(null);

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    @Test
    public void givenTankerNamesWhereActiveTankerNameLastAndTillDateNotNull_whenValidate_thenReturnSuccessStatus() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var activeTankerName = TankerNameDateValidatorTestHelper.getActiveTankerName(tankerNames);

        var date = TankerNameDateValidatorTestHelper.getCurrentDay().plusDays(3);
        activeTankerName.setSinceDate(date);
        activeTankerName.setTillDate(date);

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    // TANKER NAME LIST ELEMENTS VALIDATION
    @Test
    public void givenTankerNamesWhereBothNamesHaveSameSinceDate_whenValidate_thenReturnError() {
        // Given
        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames(2, date, date);
        var activeTankerName = TankerNameDateValidatorTestHelper.getActiveTankerName(tankerNames);

        var secondTankerName = tankerNames.get(1);
        secondTankerName.setSinceDate(activeTankerName.getSinceDate());
        String errorMsg = "tankerNamesSinceDatesMustBeDifferent";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    @Test
    public void givenTankerNamesWhereBothNamesHaveSameTillDate_whenValidate_thenReturnError() {
        // Given
        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames(2, date, date);
        var activeTankerName = TankerNameDateValidatorTestHelper.getActiveTankerName(tankerNames);

        var secondTankerName = tankerNames.get(1);
        secondTankerName.setTillDate(activeTankerName.getTillDate());
        String errorMsg = "tankerNamesTillDatesMustBeDifferent";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    @Test
    public void givenTankerNamesWhereFirstOverlapsSecondByEqualitySinceAndTillDates_whenValidate_thenReturnError() {
        // Given
        List<TankerNameDto> tankerNames = new ArrayList<>();
        var sinceDate = TankerNameDateValidatorTestHelper.getCurrentDay();
        var tillDate = sinceDate.plusDays(3);

        var first = TankerNameDateValidatorTestHelper.getTankerName("1", sinceDate, tillDate, true);
        var second = TankerNameDateValidatorTestHelper.getTankerName(
                "2", first.getTillDate(), first.getTillDate().plusDays(1));
        tankerNames.add(first);
        tankerNames.add(second);

        String errorMsg = "tankerNameDatesOverlapped";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    @Test
    public void givenTankerNamesWhereSecondTankerNameHasInvalidSinceDate_whenValidate_thenReturnError() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var secondTankerName = tankerNames.get(1);
        secondTankerName.setSinceDate(secondTankerName.getTillDate().plusDays(10));

        String errorMsg = "invalidTankerNameDates";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    @Test
    public void givenTankerNamesWhereSecondTankerNameHasInvalidTillDate_whenValidate_thenReturnError() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var secondTankerName = tankerNames.get(1);
        secondTankerName.setTillDate(secondTankerName.getSinceDate().minusDays(10));

        String errorMsg = "invalidTankerNameDates";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    @Test
    public void givenTankerNamesWhereFirstOverlapsSecond_whenValidate_thenReturnError() {
        // Given
        List<TankerNameDto> tankerNames = new ArrayList<>();
        var sinceDate = TankerNameDateValidatorTestHelper.getCurrentDay();
        var tillDate = sinceDate.plusDays(3);

        var first = TankerNameDateValidatorTestHelper.getTankerName(
                "1", sinceDate, tillDate, true);
        var second = TankerNameDateValidatorTestHelper.getTankerName(
                "2", first.getTillDate().minusDays(2), first.getTillDate().plusDays(1));
        tankerNames.add(first);
        tankerNames.add(second);

        String errorMsg = "tankerNameDatesOverlapped";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    @Test
    public void givenTankerNamesWherePeriodBetweenNamesOneDay_whenValidate_thenReturnSuccessStatus() {
        // Given
        List<TankerNameDto> tankerNames = new ArrayList<>();

        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var first = TankerNameDateValidatorTestHelper.getTankerName(
                "1", date, date, true);
        var second = TankerNameDateValidatorTestHelper.getTankerName(
                "2", first.getTillDate().minusDays(3), first.getSinceDate().minusDays(1));
        tankerNames.add(first);
        tankerNames.add(second);

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    @Test
    public void givenTankerNamesWherePeriodBetweenNamesMoreThanOneDay_whenValidate_thenReturnError() {
        // Given
        List<TankerNameDto> tankerNames = new ArrayList<>();

        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var first = TankerNameDateValidatorTestHelper.getTankerName(
                "1", date, date, true);
        var second = TankerNameDateValidatorTestHelper.getTankerName(
                "2", first.getTillDate().minusDays(3), first.getSinceDate().minusDays(2));
        tankerNames.add(first);
        tankerNames.add(second);

        String errorMsg = "tankerNameDatesOverlapped";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getMessageFromBundle());
    }

    private static class TankerNameDateValidatorTestHelper {
        private static TankerNameDateValidator getTankerNameDateValidator(List<TankerNameDto> tankerNames) {
            return new TankerNameDateValidator(tankerNames);
        }

        private static List<TankerNameDto> getSingleTankerNames(LocalDate sinceDate,
                                                                LocalDate tillDate) {
            List<TankerNameDto> tankerNames = new ArrayList<>();
            var activeTankerName = getTankerName("name", sinceDate, tillDate, true);
            tankerNames.add(activeTankerName);

            return tankerNames;
        }

        private static List<TankerNameDto> getTankerNames() {
            return getTankerNames(3, getCurrentDay(), getCurrentDay());
        }

        private static List<TankerNameDto> getTankerNames(int quantity,
                                                          LocalDate sinceDate,
                                                          LocalDate tillDate) {
            List<TankerNameDto> tankerNames = new ArrayList<>();

            String name = "name";

            for (int i = 0; i < quantity; i++) {
                if (i == 0) {
                    var activeTankerName = getTankerName(name, sinceDate, tillDate, true);
                    tankerNames.add(activeTankerName);
                    continue;
                }

                var localSinceDate = sinceDate.plusDays(i);
                var localTillDate = tillDate.plusDays(i);

                var tankerName = getTankerName(String.format("%s_%s", name, i), localSinceDate, localTillDate, false);
                tankerNames.add(tankerName);
            }

            return tankerNames;
        }

        private static TankerNameDto getTankerName(String name,
                                                   LocalDate sinceDate,
                                                   LocalDate tillDate) {
            return getTankerName(name, sinceDate, tillDate, false);
        }

        private static TankerNameDto getTankerName(String name,
                                                   LocalDate sinceDate,
                                                   LocalDate tillDate,
                                                   boolean active) {
            return TankerNameDto.builder()
                    .name(name)
                    .englishName(String.format("%s_en", name))
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .activeName(active)
                    .build();
        }

        @SuppressWarnings("all")
        private static TankerNameDto getActiveTankerName(List<TankerNameDto> tankerNames) {
            return tankerNames.stream()
                    .filter(TankerNameDto::isActiveName)
                    .findFirst()
                    .get();
        }

        private static LocalDate getCurrentDay() {
            return LocalDate.now();
        }
    }
}
