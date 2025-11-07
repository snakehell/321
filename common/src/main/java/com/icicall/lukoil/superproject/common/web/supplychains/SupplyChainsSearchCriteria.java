package com.icicall.lukoil.superproject.common.web.supplychains;

import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransshipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class SupplyChainsSearchCriteria {
    LocalDate sinceDate;
    LocalDate tillDate;
    String contractNumberTemplate;
    UUID mtrId;
    List<UUID> manufacturerIds;
    String customsCargoDeclaration;
    List<String> routeTelegrams;
    Boolean withDeviations;
    List<String> documentNumbers;
    UUID shipmentConditionId;
    List<TransshipmentActTypeDto> transshipmentActTypes;
    List<String> vehicleNumbers;
    List<Integer> tankerIds;
    UUID operationPointId;
    UUID destinationPointId;
    List<TransshipmentStatus> transshipmentStatuses;
    List<ShipmentStatus> shipmentStatuses;
    ApprovalStatus approvalStatus;
    SalesMarket salesMarket;
    List<String> salesOrderNumbers;
    List<TransferStatus> transferStatuses;
    List<TransferStatus> additionalDocumentTransferStatuses;
    List<String> planBatches;
    List<String> ids;
    boolean showDeleted;
    boolean showPrevious;
    boolean showChild;
    String shoulderNumber;
    List<ChainLinkType> documentTypes;
    List<ChainLinkType> chainLinks;
}
