package com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.Date;

@Value
@Builder
public class OperationSummaryPrintedFormPosition {

    /**
     * Английское название танкера.
     */
    String tankerName;

    /**
     * Наименование района сбыта.
     */
    String salesPlaceName;

    /**
     * Дата документа.
     */
    Date documentDate;

    /**
     * Контракт сбытовой/агентский.
     */
    String contractNumber;

    /**
     * Последнее число из ГТД.
     */
    String ccdLastNumber;

    /**
     * Номер МП.
     */
    String routeTelegramNumber;

    /**
     * Масса брутто, т.
     */
    BigDecimal volumeTonGross;

    /**
     * Масса нетто, т.
     */
    BigDecimal volumeTon;

    /**
     * Статус.
     */
    LoadingStatus loadingStatus;

    /**
     * Метод для вывода наименования в отчете в столбце B "Направление".
     */
    public String getDestination() {
        return tankerName == null
                ? salesPlaceName
                : tankerName;
    }
}
