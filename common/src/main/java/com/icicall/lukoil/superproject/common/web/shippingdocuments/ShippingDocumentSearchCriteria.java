package com.icicall.lukoil.superproject.common.web.shippingdocuments;

import lombok.Builder;
import lombok.Value;

import java.time.Year;

@Value
@Builder
public class ShippingDocumentSearchCriteria {
    String code;
    String transportationOrderNumber;
    Integer planBatchId;
    String routeTelegramNumber;
    /**
     * Год отгрузки по МП.
     */
    Year routeTelegramPeriod;
    String paymentAssignmentNumber;
}
