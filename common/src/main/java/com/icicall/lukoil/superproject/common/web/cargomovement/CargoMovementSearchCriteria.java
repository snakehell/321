package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class CargoMovementSearchCriteria {
    ReportDataType reportDataType;
    CargoType cargoType;
    MaterialTechnicalResourceNodeDto mtrNode;
    OilTypeDto oilType;
    SalesMarket salesMarket;
    List<UUID> manufacturerIds;
    ShipmentConditionDto shipmentCondition;
    List<Integer> tankerIds;
    List<String> routeTelegrams;
    List<String> vehicleNumbers;
    List<String> documentNumbers;
    List<String> shipmentVehicleNumbers;
    List<String> shipmentDocumentNumbers;
    List<String> planBatches;
    List<String> ids;
    String nominationPosition;
    List<String> salesOrderNumbers;
    Operation operation;
    LocalDate sinceDate;
    LocalDate tillDate;
    String customsCargoDeclaration;
    Collection<UUID> operationPointIds;
    Collection<UUID> departurePointIds;
    Collection<UUID> destinationPointIds;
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
    @Builder.Default
    boolean restricted = true;

    public String validate() {
        if (cargoType == null) {
            return "needChooseCargoType";
        }

        return null;
    }
}
