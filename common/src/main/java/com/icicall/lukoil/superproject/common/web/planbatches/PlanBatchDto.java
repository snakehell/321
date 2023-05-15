package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.YearMonth;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchDto implements Serializable, Identifiable<Integer> {
    Integer id;
    String number;
    LocalDate creationDate;
    BusinessOperationDto businessOperation;
    CargoType cargoType;
    OilTypeDto oilType;
    MaterialTechnicalResourceDto mtr;
    AmountDto amount;
    YearMonth shippingPeriod;
    ContractDto salesContract;
    ContractPositionDto salesContractPosition;
    ContractDto salesOrder;
    ContractPositionDto salesOrderPosition;
    ContractDto purchaseContract;
    ContractPositionDto purchaseContractPosition;
    SupplyDirectionDto supplyDirection;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    CounterpartyDto consignor;
    CounterpartyDto producer;
    CounterpartyDto consignee;
    CounterpartyDto customer;
    ShipmentConditionDto shipmentCondition;
    PlanBatchType planBatchType;
    boolean deleted;
}
