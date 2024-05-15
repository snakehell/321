package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CargoMovementReportDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    ApprovalStatus approvalStatus;
    TransshipmentActTypeDto actType;
    TransferStatus transferStatus;
    TransferStatus additionalDocumentsTransferStatus;
    ReportDataType dataType;
    ShipmentConditionDto shipmentCondition;
    String shipmentConditionName;
    RouteTelegramNumberReportDto routeTelegramNumbers;
    String number;
    LocalDate date;
    CargoType cargoType;
    UUID mtrId;
    String mtrName;
    Operation operation;
    BigDecimal volume;
    String vehicleNumber;
    RouteNodeDto operationPoint;
    RouteNodeDto destinationPoint;
    RouteNodeDto shipmentPoint;
    String shipmentPointName;
    String manufacturerName;
    ContractDto salesOrder;
    UUID salesOrderPositionsId;
    boolean additionalDocumentsExist;
    String customsCargoDeclaration;
    Integer tankerId;
    boolean deleted;
    boolean hasLinkedDocuments;
    ChildDocumentsReportDto childDocuments;
    BigDecimal remains;
    BigDecimal documentValue;
    BigDecimal grossVolume;
    BigDecimal gostVolume;
    BigDecimal barrelVolume;
    BigDecimal deviation;
    LoadingOrdersReportDto loadingOrders;
    StampDatesReportDto stampDates;
    String contractNumber;

    boolean selected;

    public boolean canBeDeleted() {
        return !deleted
                && !hasLinkedDocuments
                && approvalStatus == ApprovalStatus.DRAFT;
    }
}
