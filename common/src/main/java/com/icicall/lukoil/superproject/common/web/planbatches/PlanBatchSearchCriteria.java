package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;

@Value
@Builder
public class PlanBatchSearchCriteria {
    String username;
    String template;
    String number;
    CargoType cargoType;
    PlanBatchType planBatchType;
    MaterialTechnicalResourceNodeDto mtrNode;
    OilTypeDto oilType;
    CounterpartyDto producer;
    SupplyDirectionDto supplyDirection;
    YearMonth shippingPeriod;
    ContractDto purchaseContract;
    ContractDto salesContract;
    ShipmentConditionDto shipmentCondition;
    String orderNumberTemplate;
    String paymentAssignmentNumberTemplate;
    String routeTelegramNumberTemplate;
}
