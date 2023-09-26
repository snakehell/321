package com.icicall.lukoil.superproject.common.web.businessoperations;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class BusinessOperationDto implements Serializable, Identifiable<UUID> {
    UUID id;
    String code;
    String name;
    String description;
    Market market;
    PlanBatchType planBatchType;
    List<CargoType> cargoTypes;
    ShipmentConditionDto shipmentCondition;
    boolean transportable;
    boolean destinationPointRequired;

    public String getDocumentNumber() {
        return code + "/" + name;
    }
}
