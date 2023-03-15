package com.icicall.lukoil.superproject.common.web.cargomovement;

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
    ShipmentConditionDto shipmentCondition;
    MaterialTechnicalResourceNodeDto mtrNode;
    DocumentType documentType;
    LocalDate sinceDate;
    LocalDate tillDate;
    String routeTelegram;
    TankerDto tanker;
    String vehicleNumber;
    String documentNumber;
    RouteNodeDto operationPoint;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    CounterpartyDto manufacturer;
}
