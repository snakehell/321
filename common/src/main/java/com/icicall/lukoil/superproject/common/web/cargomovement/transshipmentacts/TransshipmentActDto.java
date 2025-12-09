package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.transportevents.TransportEventsInfo;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActDto
        implements Serializable, Identifiable<UUID>, ExportEntity, DocumentInfo, TransportEventsInfo {
    @EqualsAndHashCode.Include
    @Builder.Default
    UUID id = UUID.randomUUID();
    @Builder.Default
    TransshipmentActCreator creator = TransshipmentActCreator.USER;
    String number;
    LocalDate date;
    LocalDate deliveryDate;
    LocalDate arrivalDate;
    LocalDate forwardingTerminationDate;
    LocalDate borderCrossingDate;
    TransshipmentActTypeDto actType;
    Operation operation;
    CargoType cargoType;
    ContractDto salesOrder;
    ContractPositionDto salesOrderPosition;
    MaterialTechnicalResourceNodeDto material;
    ShipmentConditionDto shipmentCondition;
    RouteNodeDto transshipmentPoint;
    RouteNodeDto destinationPoint;
    RouteNodeDto arrivalPoint;
    RouteNodeDto forwardingTerminationPoint;
    RouteNodeDto borderCrossingPoint;
    TankerDto tanker;
    String vehicleNumber;
    Instant lastChangeTimestamp;
    BigDecimal documentValue;
    boolean technicalTransshipmentShift;
    ContractDto salesContract;
    ContractPositionDto salesContractPosition;
    SupplyConditionDto salesContractSupplyCondition;
    SupplyDirectionDto salesContractSupplyDirection;
    @Builder.Default
    ApprovalStatus approvalStatus = ApprovalStatus.DRAFT;
    Instant approvalStatusTimestamp;
    Instant additionalDocumentsVersion;
    AmountDto amount;
    @Builder.Default
    List<AmountDto> additionalAmounts = new ArrayList<>();
    @Builder.Default
    List<TransshipmentActPositionDto> positions = new ArrayList<>();
    @Builder.Default
    List<VolumeWeightRecalculationParamDto> volumeWeightRecalculationParams = new ArrayList<>();
    @Builder.Default
    List<AdditionalDocumentDto> additionalDocuments = new ArrayList<>();

    /**
     * Поле используется при расчете остатка акта к распределению при связке актов по трубе Транснефть.
     */
    BigDecimal remains;

    @Override
    public String getEntityId() {
        return id == null
                ? null
                : id.toString();
    }

    @Override
    public Instant getEntityIntegrationVersion() {
        return approvalStatusTimestamp;
    }

    public boolean isApproved() {
        return approvalStatus == ApprovalStatus.APPROVED;
    }

    public boolean hasPrimaryPosition() {
        return hasPrimaryPosition(null);
    }

    public boolean hasPrimaryPosition(TransshipmentActPositionDto excludedPosition) {
        if (positions == null || positions.isEmpty()) {
            return false;
        }

        return positions.stream()
                .filter(pos -> !pos.isDeleted() && (excludedPosition == null || !pos.equals(excludedPosition)))
                .anyMatch(TransshipmentActPositionDto::isPrimaryPosition);
    }

    public boolean isNewlyCreated() {
        return lastChangeTimestamp == null;
    }
}
