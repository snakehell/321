package com.icicall.lukoil.superproject.common.web;

import java.time.Period;
import java.time.YearMonth;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Временной период с разбиением на равные интервалы (квартал по месяцам, год по кварталам).
 */
public interface SplitPeriodType {
    /**
     * Количество интервалов в периоде.
     */
    int partitionsCount();

    /**
     * Длительность интервала.
     */
    Period partitionDuration();

    /**
     * Общая длительность периода в месяцах.
     */
    default long duration() {
        return partitionDuration().multipliedBy(partitionsCount())
                .toTotalMonths();
    }

    /**
     * Возвращает перечень интервалов в периоде в виде начального месяца интервала.
     * @param periodStart   начальный месяц периода.
     */
    default Stream<YearMonth> buildPartitions(final YearMonth periodStart) {
        Period period = partitionDuration();
        return IntStream.range(0, partitionsCount())
                .mapToObj(i -> periodStart.plus(period.multipliedBy(i)));
    }

    /**
     * Возвращает начальный месяц запрошенного интервала.
     * @param partitionOrdinal  порядковый номер интервала.
     * @param periodStart       начальный месяц периода.
     */
    default YearMonth getPartition(int partitionOrdinal, final YearMonth periodStart) {
        if (partitionOrdinal < 1 || partitionOrdinal > partitionsCount()) {
            throw new IllegalArgumentException("Unknown partition: " + partitionOrdinal);
        }
        return periodStart.plus(partitionDuration().multipliedBy(partitionOrdinal - 1));
    }
}
