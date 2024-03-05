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
        var errorMsg = "tankerNamesCannotBeEmpty";
        var validator =
                TankerNameDateValidatorTestHelper.getTankerNameDateValidator(Collections.emptyList());

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Дата ПО = null тогда ОК
    @Test
    public void givenSingleTankerNameWithNullTillDate_whenValidate_thenReturnSuccessStatus() {
        // Given
        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames(1, date);
        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    // Дата ПО != null тогда ошибка
    @Test
    public void givenSingleTankerNameWithNotNullTillDate_whenValidate_thenReturnError() {
        // Given
        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames(1, date);
        var activeTankerName = tankerNames.get(0);
        activeTankerName.setTillDate(LocalDate.now().plusDays(1));

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);
        var errorMsg = "invalidActiveTankerNameWithFilledTillDate";

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Дата ПО у активного наименования = null тогда ОК
    @Test
    public void givenTankerNamesWhereActiveNameHasNullTillDate_whenValidate_thenReturnSuccessStatus() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    // Дата ПО у активного наименования != null тогда ошибка
    @Test
    public void givenTankerNamesWhereActiveNameHasFilledTillDate_whenValidate_thenReturnError() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();

        var activeTankerName = tankerNames.get(0);
        activeTankerName.setTillDate(activeTankerName.getSinceDate().plusDays(5));

        var errorMsg = "invalidActiveTankerNameWithFilledTillDate";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Дата ПО у исторических наименований != null тогда ОК
    @Test
    public void givenTankerNamesWithFilledTillDateInHistoryName_whenValidate_thenReturnSuccessStatus() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    // Дата ПО у исторических наименований = null тогда ошибка
    @Test
    public void givenTankerNamesWithNullTillDateInHistoryName_whenValidate_thenReturnError() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var lastHistoryTankerName = tankerNames.get(tankerNames.size() - 1);
        lastHistoryTankerName.setTillDate(null);
        var errorMsg = "invalidHistoryTankerNameWithNullTillDate";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);
        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Есть одинаковые поля Дата С тогда ошибка
    @Test
    public void givenTankerNamesWhereBothNamesHaveSameSinceDate_whenValidate_thenReturnError() {
        // Given
        var date = TankerNameDateValidatorTestHelper.getCurrentDay().minusDays(4);

        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var activeTankerName = tankerNames.get(0);

        tankerNames.stream()
                .filter(tn -> !tn.equals(activeTankerName))
                .forEach(tankerName -> tankerName.setSinceDate(date));

        String errorMsg = "tankerNamesSinceDatesMustBeDifferent";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Есть одинаковые поля Дата ПО тогда ошибка
    @Test
    public void givenTankerNamesWhereBothNamesHaveSameTillDate_whenValidate_thenReturnError() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var activeTankerName = tankerNames.get(0);

        tankerNames.stream()
                .filter(tn -> !tn.equals(activeTankerName))
                .forEach(tankerName -> tankerName.setTillDate(LocalDate.now().minusDays(3)));

        String errorMsg = "tankerNamesTillDatesMustBeDifferent";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Период между наименованиями равен 1 дню тогда ОК
    @Test
    public void givenTankerNamesWherePeriodBetweenNamesOneDay_whenValidate_thenReturnSuccessStatus() {
        // Given
        List<TankerNameDto> tankerNames = new ArrayList<>();

        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var activeTankerName = TankerNameDateValidatorTestHelper.getTankerName(
                "1", date, null);
        var historyTankerName = TankerNameDateValidatorTestHelper.getTankerName(
                "2", date.minusDays(3), date.minusDays(1));
        tankerNames.add(activeTankerName);
        tankerNames.add(historyTankerName);

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertFalse(validTankerNameDates.isFailure());
    }

    // Период между наименованиями больше 1 дня тогда ошибка
    @Test
    public void givenTankerNamesWherePeriodBetweenNamesMoreThanOneDay_whenValidate_thenReturnError() {
        // Given
        List<TankerNameDto> tankerNames = new ArrayList<>();

        var date = TankerNameDateValidatorTestHelper.getCurrentDay();

        var activeTankerName = TankerNameDateValidatorTestHelper.getTankerName(
                "1", date, null);
        var historyTankerName = TankerNameDateValidatorTestHelper.getTankerName(
                "2", date.minusDays(3), date.minusDays(2));
        tankerNames.add(activeTankerName);
        tankerNames.add(historyTankerName);

        String errorMsg = "tankerNameDatesOverlapped";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Некорректные даты у наименования с признаком активная тогда ошибка
    @Test
    public void givenTankerNamesWhereTankerNameWithActiveSignHasInvalidDates_whenValidate_thenReturnError() {
        // Given
        var tankerNames = TankerNameDateValidatorTestHelper.getTankerNames();
        var activeTankerName = tankerNames.get(0);
        activeTankerName.setSinceDate(LocalDate.now().minusDays(tankerNames.size() + 1));
        activeTankerName.setTillDate(LocalDate.now().minusDays(tankerNames.size() + 2));

        TankerNameDto nextActiveTankerName = tankerNames.get(1);
        nextActiveTankerName.setTillDate(null);

        String errorMsg = "invalidTankerNameDates";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Даты исторического наименования залезают в период другого наименования,
    // где актуальное наименование лежит в диапазон предыдущего наименования тогда ошибка
    @Test
    public void givenTankerNamesWhereFirstOverlapsSecond_whenValidate_thenReturnError() {
        // Given
        List<TankerNameDto> tankerNames = new ArrayList<>();
        var sinceDate = TankerNameDateValidatorTestHelper.getCurrentDay();

        var activeTankerName = TankerNameDateValidatorTestHelper.getTankerName(
                "1", sinceDate, null);
        var historyTankerName = TankerNameDateValidatorTestHelper.getTankerName(
                "2", sinceDate.minusDays(2), sinceDate.plusDays(1));
        tankerNames.add(activeTankerName);
        tankerNames.add(historyTankerName);

        String errorMsg = "tankerNameDatesOverlapped";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    // Даты исторического наименования залезают в период другого наименования,
    // где Дата С предыдущего наименования равна Дате ПО следующего наименования тогда ошибка
    @Test
    public void givenTankerNamesWhereFirstOverlapsSecondByEqualitySinceAndTillDates_whenValidate_thenReturnError() {
        // Given
        List<TankerNameDto> tankerNames = new ArrayList<>();
        var sinceDate = TankerNameDateValidatorTestHelper.getCurrentDay();

        var activeTankerName = TankerNameDateValidatorTestHelper.getTankerName("1", sinceDate, null);
        var historyTankerName = TankerNameDateValidatorTestHelper.getTankerName("2", sinceDate.minusDays(3), sinceDate);
        tankerNames.add(activeTankerName);
        tankerNames.add(historyTankerName);

        String errorMsg = "tankerNameDatesOverlapped";

        var validator = TankerNameDateValidatorTestHelper.getTankerNameDateValidator(tankerNames);

        // When
        var validTankerNameDates = validator.isValidTankerNameDates();

        // Then
        Assertions.assertEquals(errorMsg, validTankerNameDates.getBundleKey());
    }

    private static class TankerNameDateValidatorTestHelper {
        private static TankerNameDateValidator getTankerNameDateValidator(List<TankerNameDto> tankerNames) {
            return new TankerNameDateValidator(tankerNames);
        }

        private static List<TankerNameDto> getTankerNames() {
            return getTankerNames(3, getCurrentDay());
        }

        private static List<TankerNameDto> getTankerNames(int quantity, LocalDate date) {
            List<TankerNameDto> tankerNames = new ArrayList<>();

            String name = "name";

            for (int i = 0; i < quantity; i++) {
                if (i == 0) {
                    var activeTankerName = getTankerName(name, date, null);
                    tankerNames.add(activeTankerName);
                    continue;
                }

                var tankerName = getTankerName(String.format("%s_%s", name, i), date.minusDays(i), date.minusDays(i));
                tankerNames.add(tankerName);
            }

            return tankerNames;
        }

        private static TankerNameDto getTankerName(String name,
                                                   LocalDate sinceDate,
                                                   LocalDate tillDate) {
            return TankerNameDto.builder()
                    .name(name)
                    .englishName(String.format("%s_en", name))
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .build();
        }

        private static LocalDate getCurrentDay() {
            return LocalDate.now();
        }
    }
}
