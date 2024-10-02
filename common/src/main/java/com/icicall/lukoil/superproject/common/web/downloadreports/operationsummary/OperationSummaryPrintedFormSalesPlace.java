package com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary;

import lombok.Value;

import java.util.List;

@Value
public class OperationSummaryPrintedFormSalesPlace {

    /**
     * Район сбыта.
     */
    String salesPlace;

    /**
     * Строки отчета.
     * Одна строка выгрузки содержит информацию об одной плановой партии с данными по документам продажи,
     * сгруппированными по району сбыта.
     */
    List<OperationSummaryPrintedFormPosition> positions;

    /**
     * Метод для подсчета строк в отчете, используется для корректного отображения области печати.
     */
    int getRowsCount() {
        return positions.size() + 1;
    }
}
