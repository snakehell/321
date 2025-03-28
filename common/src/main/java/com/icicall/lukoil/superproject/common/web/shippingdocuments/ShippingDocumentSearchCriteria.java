package com.icicall.lukoil.superproject.common.web.shippingdocuments;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.time.Year;

@Value
@Builder
public class ShippingDocumentSearchCriteria {
    String code;
    String transportationOrderNumber;
    Integer planBatchId;
    String routeTelegramNumber;
    LocalDate routeTelegramDate;
    /**
     * Год отгрузки по МП.
     */
    Year routeTelegramPeriod;
    String paymentAssignmentNumber;
    /**
     * Признак поиска документа без пометки на удаление.
     * Активность комплекта документов на транспортировку определяется в том числе активностью связанной ПП.
     */
    Boolean onlyActive;
}
