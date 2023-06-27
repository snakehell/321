package com.icicall.lukoil.superproject.common.integration.transshipmentacts;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class PreviousStageDispatchTransshipmentActData {
    String actNumberPrevious;
    LocalDate actDatePrevious;
    String vehicleCodePrevious;
    String vehicleNumberPrevious;
}
