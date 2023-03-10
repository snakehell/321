package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SearchCriteria {
    CargoType cargoType;
    ShipmentConditionDto shipmentCondition;
    MaterialTechnicalResourceNodeDto mtrNode;
}
