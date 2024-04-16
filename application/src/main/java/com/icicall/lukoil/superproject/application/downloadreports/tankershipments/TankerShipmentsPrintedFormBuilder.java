package com.icicall.lukoil.superproject.application.downloadreports.tankershipments;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentFlatRow;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerShipmentsPrintedFormBuilder {

    TankerShipmentsPrintedFormQuery tankerShipmentsPrintedFormQuery;

    /**
     * Строит отчет танкерных отгрузок на основе критериев поиска.
     *
     * @param searchCriteria критерии поиска.
     * @return отчет {@link TankerShipmentsPrintedForm}.
     */
    public TankerShipmentsPrintedForm build(@NonNull TankerShipmentsSearchCriteria searchCriteria) {
        List<TankerShipmentFlatRow> flatRows = tankerShipmentsPrintedFormQuery.perform(searchCriteria);

        if (CollectionUtils.isEmpty(flatRows)) {
            return null;
        }

        // Группировка строк по терминалу; заводу; материалу + контракту; месяцу отгрузки
        var groupedRows = flatRows.stream()
                .collect(Collectors.groupingBy(TankerShipmentFlatRow::getTerminal,
                        Collectors.groupingBy(TankerShipmentFlatRow::getRefinery,
                                Collectors.groupingBy(item -> Pair.of(item.getMaterial(), item.getContract()),
                                        Collectors.groupingBy(TankerShipmentFlatRow::getFirstMonthDay,
                                                Collectors.mapping(TankerShipmentFlatRow::getShipped,
                                                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)))))));

        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR_FULL);

        return TankerShipmentsPrintedForm.builder()
                .since(monthYearFormatter.format(searchCriteria.getSincePeriod()))
                .till(monthYearFormatter.format(searchCriteria.getTillPeriod()))
                .terminals(buildTerminals(groupedRows))
                .months(buildMonths(searchCriteria))
                .build();
    }

    /**
     * Строит список объектов {@link TankerShipmentsPrintedForm.TerminalItem} <br>
     * на основе сгруппированных данных по терминалам.
     *
     * @param groupedRows сгруппированные данные по терминалам.
     * @return список терминалов.
     */
    private List<TankerShipmentsPrintedForm.TerminalItem> buildTerminals(
            Map<String, Map<String, Map<Pair<String, String>, Map<Date, BigDecimal>>>> groupedRows) {

        return groupedRows.entrySet()
                .stream()
                .map(terminalEntry -> TankerShipmentsPrintedForm.TerminalItem.builder()
                        .terminal(terminalEntry.getKey())
                        .refineries(buildRefineries(terminalEntry.getValue()))
                        .build())
                .sorted(Comparator.comparing(TankerShipmentsPrintedForm.TerminalItem::getTerminal))
                .collect(Collectors.toList());
    }

    /**
     * Строит список объектов {@link TankerShipmentsPrintedForm.RefineryItem} <br>
     * на основе сгруппированных данных по заводам.
     *
     * @param refineryMap сгруппированные данные по заводам.
     * @return список заводов.
     */
    private List<TankerShipmentsPrintedForm.RefineryItem> buildRefineries(
            Map<String, Map<Pair<String, String>, Map<Date, BigDecimal>>> refineryMap) {

        return refineryMap.entrySet()
                .stream()
                .map(refineryEntry -> TankerShipmentsPrintedForm.RefineryItem.builder()
                        .refinery(refineryEntry.getKey())
                        .refineryPositions(buildRefineryPositions(refineryEntry.getValue()))
                        .build())
                .sorted(Comparator.comparing(TankerShipmentsPrintedForm.RefineryItem::getRefinery))
                .collect(Collectors.toList());
    }

    /**
     * Строит список объектов {@link TankerShipmentsPrintedForm.RefineryItemPosition} <br>
     * на основе сгруппированных данных по позициям завода.
     *
     * @param refineryPositionMap сгруппированные данные по позициям завода.
     * @return список позиций заводов.
     */
    private List<TankerShipmentsPrintedForm.RefineryItemPosition> buildRefineryPositions(
            Map<Pair<String, String>, Map<Date, BigDecimal>> refineryPositionMap) {

        return refineryPositionMap.entrySet()
                .stream()
                .map(refineryPositionsEntry -> TankerShipmentsPrintedForm.RefineryItemPosition.builder()
                        .material(refineryPositionsEntry.getKey().getLeft())
                        .contract(refineryPositionsEntry.getKey().getRight())
                        .positionValues(buildPositionValues(refineryPositionsEntry.getValue()))
                        .build())
                .sorted(Comparator.comparing(TankerShipmentsPrintedForm.RefineryItemPosition::getContract,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(TankerShipmentsPrintedForm.RefineryItemPosition::getMaterial))
                .collect(Collectors.toList());
    }

    /**
     * Строит список объектов {@link TankerShipmentsPrintedForm.PositionValue} <br>
     * на основе сгруппированных данных по значениям позиций.
     *
     * @param positionValueMap сгруппированные данные по значениям позиций.
     * @return список значений позиций.
     */
    private List<TankerShipmentsPrintedForm.PositionValue> buildPositionValues(Map<Date, BigDecimal> positionValueMap) {

        return positionValueMap.entrySet()
                .stream()
                .map(positionValueEntry -> TankerShipmentsPrintedForm.PositionValue.builder()
                        .firstMonthDay(positionValueEntry.getKey())
                        .shipped(positionValueEntry.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Метод для получения списка месяцев в заданном интервале.
     * @param searchCriteria критерии поиска с заданным интервалом.
     * @return список месяцев в указанном интервале.
     */
    private static List<Date> buildMonths(TankerShipmentsSearchCriteria searchCriteria) {
        YearMonth currentMonth = searchCriteria.getSincePeriod();
        List<Date> months = new ArrayList<>();

        while (!currentMonth.isAfter(searchCriteria.getTillPeriod())) {
            months.add(convertToDate(currentMonth.atDay(1)));

            currentMonth = currentMonth.plusMonths(1);
        }
        return months;
    }
}
