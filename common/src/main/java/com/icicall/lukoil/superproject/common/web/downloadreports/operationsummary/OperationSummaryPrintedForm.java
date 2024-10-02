package com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import lombok.Value;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.capitalize;

/**
 * Excel отчет из РМ "Оперативная сводка".
 */
@Value
public class OperationSummaryPrintedForm {

    /**
     * Месяц отгрузки плановых партий в отчете.
     */
    YearMonth month;

    /**
     * Дата создания отчета.
     */
    LocalDate date;

    /**
     * Строки отчета.
     * Первая строка содержит наименование производителя.
     * Вторая строка содержит наименование Района сбыта.
     * Потом идут строки выгрузки, каждая из которых содержит информацию об одной плановой партии с данными по
     * документам продажи, сгруппированными по району сбыта и производителю.
     */
    List<OperationSummaryPrintedFormProducer> producers;

    /**
     * Метод возвращает количество строк в отчете.
     * Используется для корректного определения области печати.
     * 7 - верхний отступ в шаблоне.
     */
    public int getRowsCount() {
        return producers.stream()
                .mapToInt(OperationSummaryPrintedFormProducer::getRowsCount)
                .sum() + 7;
    }

    /**
     * Метод возвращает количество столбцов в отчете.
     * Используется для корректного определения области печати.
     */
    public int getColumnsCount() {
        return 8;
    }

    public String getFormattedMonth() {
        return capitalize(convertToNominativeCase(month));
    }

    public String getFormattedDate() {
        return DateUtils.getDateFormatter(DEFAULT).format(date);
    }
}
