package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;

@Value
@Builder
public class CargoMovementSearchCriteria {
    ReportDataType reportDataType;
    CargoType cargoType;
    MaterialTechnicalResourceNodeDto mtrNode;
    OilTypeDto oilType;
    SalesMarket salesMarket;
    CounterpartyDto manufacturer;
    ShipmentConditionDto shipmentCondition;
    TankerDto tanker;
    List<String> routeTelegrams;
    List<String> vehicleNumbers;
    List<String> documentNumbers;
    List<String> shipmentVehicleNumbers;
    List<String> shipmentDocumentNumbers;
    List<String> planBatches;
    List<String> ids;
    List<String> salesOrderNumbers;
    Operation operation;
    LocalDate sinceDate;
    LocalDate tillDate;
    String customsCargoDeclaration;
    RouteNodeDto operationPoint;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    String username;
    String userCompanyId;
    List<TransshipmentActTypeDto> transshipmentActTypes;
    List<TransferStatus> transferStatuses;
    List<TransferStatus> additionalDocumentTransferStatuses;
    boolean showDeleted;
    ApprovalStatus approvalStatus;
    List<ShipmentStatus> shipmentStatuses;
    List<TransshipmentStatus> transshipmentStatuses;
    Boolean withDeviations;
    LocalDate shipmentDateSince;
    LocalDate shipmentDateTill;
    String contractNumberTemplate;
    String salesContractNumberTemplate;
    String purchaseContractNumberTemplate;
}
