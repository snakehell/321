package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class TransshipmentActTypeSearchCriteria {
    List<UUID> ids;
    ActionType actionType;
    Boolean outside;
    ShipmentConditionDto shipmentCondition;
}
