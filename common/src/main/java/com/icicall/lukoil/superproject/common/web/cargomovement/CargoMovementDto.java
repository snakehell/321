package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CargoMovementDto implements Serializable, Identifiable {
    @EqualsAndHashCode.Include
    UUID id;
    DocumentType documentType;
    CargoType cargoType;
    ShipmentConditionDto shipmentCondition;
    String number;
    LocalDate date;
    BigDecimal volume;
    BigDecimal netGost;
    BigDecimal netAstm;
    BigDecimal barrels;
    String batchNumber;
    String routeTelegram;
    CounterpartyDto manufacturer;
    MaterialTechnicalResourceNodeDto mtr;
    OilTypeDto oilType;
    RouteNodeDto operationPoint;
    RouteNodeDto destinationPoint;
    RouteNodeDto departurePoint;
    SupplyDirectionDto supplyDirection;
    CounterpartyDto consignee;
    String gtd;
    ContractDto contract;
    CounterpartyDto shipper;
    LocalDate shippingDate;
    String wagonNumber;
    String railwayBillNumber;
    LocalDate wagonArrivalDate;
    BigDecimal netWeight;

    @Builder.Default
    List<PlanBatchDto> planBatches = new ArrayList<>();

    /**
     * Качественные характеристики.
     */
    String certificateNumber;
    String certificateDate;
    String densityAt15Degrees;
    String densityAt20Degrees;
    String saltContent;
    String waterContent;
    String mechanicalImpuritiesContent;
    String sulfurContent;
    String chlorideSaltsContent;
}
