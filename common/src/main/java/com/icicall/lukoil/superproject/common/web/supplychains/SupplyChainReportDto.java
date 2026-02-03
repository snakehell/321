package com.icicall.lukoil.superproject.common.web.supplychains;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Звено цепочки поставок.
 */
@Data
@Builder
public class SupplyChainReportDto {
    ChainGroupDto chainGroup;
    UUID actId;
    UUID positionId;
    UUID shortageId;
    UUID inventoryId;
    UUID inventoryPositionId;
    Integer shoulderNumber;
    String shoulderNumberString;
    ChainOperation chainOperation;
    TransferStatus transferStatus;
    TransferStatus additionalDocumentsTransferStatus;
    ApprovalStatus approvalStatus;
    String documentNumber;
    LocalDate documentDate;
    String vehicleNumber;
    BigDecimal volume;
    BigDecimal deviationOrRemainder;
    BigDecimal deviationOrRemainderPercent;
    RouteNodeDto operationPoint;
    RouteNodeDto destinationPoint;
    String customsCargoDeclaration;
    ShipmentConditionDto shipmentCondition;
    TransshipmentActTypeDto actType;
    List<DocumentInfo> loadingOrdersInfo;
    String stampDatesInfo;
    String routeTelegramNumber;
    DocumentInfo previousDocument;
    UUID salesOrderId;
    UUID salesOrderPositionsId;
    Integer tankerId;
    boolean deleted;

    boolean selected;

    public boolean isShipment() {
        return chainOperation == ChainOperation.DISPATCH && actId == null;
    }

    public boolean isSurplus() {
        return chainOperation == ChainOperation.SURPLUS;
    }

    public boolean isActPosition() {
        return actId != null;
    }

    public boolean isShortage() {
        return chainOperation == ChainOperation.SHORTAGE;
    }

    public UUID getChainGroupId() {
        return getChainGroup().getId();
    }

    public String getStyleClass() {
        if (isDeleted()) {
            return "deleted";
        }

        return getShoulderNumber() % 2 == 0
                ? "even-row"
                : "";
    }
}
