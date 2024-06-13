package com.icicall.lukoil.superproject.common.integration.transshipmentacts;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class PreviousStageTransshipmentActData {
    String actNumber;
    LocalDate actDate;
    String shipmentConditionCode;
    String vehicleCode;
    String vehicleNumber;
    String vehicleNameId;

    public boolean isPipeTransportation() {
        return KsssCodeConstants.ShipmentCondition.PIPE.equals(shipmentConditionCode);
    }
}
