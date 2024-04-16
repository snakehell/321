package com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * Excel отчет из РМ "Танкерные отгрузки".
 */
@Value
@Builder
public class TankerShipmentsPrintedForm {
    /**
     * Период с.
     */
    String since;

    /**
     * Период по.
     */
    String till;

    /**
     * Список терминалов.
     */
    @Builder.Default
    List<TerminalItem> terminals = new ArrayList<>();

    /**
     * Список месяцев (хранится первый день месяца {@link Date}
     * для распознавания в Excel-шаблоне).
     */
    @Builder.Default
    List<Date> months = new ArrayList<>();

    @Value
    @Builder
    public static class TerminalItem {
        /**
         * Терминал.
         */
        String terminal;

        /**
         * Список заводов отгрузки. Одному терминалу соответствует несколько заводов отгрузки.
         */
        @Builder.Default
        List<RefineryItem> refineries = new ArrayList<>();

        /**
         * Возвращает кол-во строк для объединения ячеек по высоте для одного Терминала.
         */
        @SuppressWarnings("unused")
        public int getMergedRowsQuantityByHeight() {
            int refineryPositionsQuantity = refineries.stream()
                    .map(RefineryItem::getRefineryPositions)
                    .mapToInt(Collection::size)
                    .sum();

            int refineryQuantityForEachTerminal = refineries.size();

            return refineryPositionsQuantity + refineryQuantityForEachTerminal;
        }
    }

    @Value
    @Builder
    public static class RefineryItem {
        /**
         * Завод отгрузки.
         */
        String refinery;

        /**
         * Позиции завода (связка материала и контракта).
         */
        @Builder.Default
        List<RefineryItemPosition> refineryPositions = new ArrayList<>();
    }

    @Value
    @Builder
    public static class RefineryItemPosition {
        /**
         * Материал.
         */
        String material;

        /**
         * Контракт.
         */
        String contract;

        /**
         * Значения позиций (месяц, отгружено).
         */
        @Builder.Default
        List<PositionValue> positionValues = new ArrayList<>();

        /**
         * Метод для получения отгруженного объема за текущий месяц.
         * @param  firstMonthDay Первый день месяца (столбец для которого нужно найти объем)
         * @return Отгруженное за месяц значение
         */
        @SuppressWarnings("unused")
        public BigDecimal getMonthValue(Date firstMonthDay) {
            return positionValues.stream()
                    .filter(pv -> pv.getFirstMonthDay().equals(firstMonthDay))
                    .map(PositionValue::getShipped)
                    .findFirst()
                    .orElse(BigDecimal.ZERO);
        }
    }

    @Value
    @Builder
    public static class PositionValue {
        /**
         * Первый день месяца.
         */
        Date firstMonthDay;

        /**
         * Отгружено.
         */
        BigDecimal shipped;
    }
}
