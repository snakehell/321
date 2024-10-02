package com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.Value;

import java.util.List;

@Value
public class OperationSummaryPrintedFormProducer {

    /**
     * Производитель.
     */
    CounterpartyDto producer;

    /**
     * Строки отчета.
     * Первая строка содержит наименование Района сбыта.
     * Потом идут строки выгрузки, каждая из которых содержит информацию об одной плановой партии с данными по
     * документам продажи, сгруппированными по району сбыта и производителю.
     */
    List<OperationSummaryPrintedFormSalesPlace> salesPlaces;

    /**
     * Метод для подсчета строк в отчете, используется для корректного отображения области печати.
     */
    public int getRowsCount() {
        return salesPlaces.stream()
                .mapToInt(OperationSummaryPrintedFormSalesPlace::getRowsCount)
                .sum() + 1;
    }
}
