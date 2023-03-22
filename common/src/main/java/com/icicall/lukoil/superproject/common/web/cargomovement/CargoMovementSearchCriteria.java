package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class CargoMovementSearchCriteria {
    CargoType cargoType;
    MaterialTechnicalResourceNodeDto mtrNode;
    OilTypeDto oilType;
    CounterpartyDto manufacturer;
    ShipmentConditionDto shipmentCondition;
    TankerDto tanker;
    String routeTelegram;
    String vehicleNumber;
    DocumentType documentType;
    LocalDate sinceDate;
    LocalDate tillDate;
    String documentNumber;
    RouteNodeDto operationPoint;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
}
