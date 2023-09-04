package com.icicall.lukoil.superproject.common.web.transportationorders;

import lombok.Builder;
import lombok.Value;

import java.time.Year;

@Value
@Builder
public class TransportationOrderSearchCriteria {
    String code;
    String number;
    Integer planBatchId;
    String routeTelegramNumber;
    Year routeTelegramPeriod;
    String paymentAssignmentNumber;
}
