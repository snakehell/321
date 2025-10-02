package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.DocumentInfo;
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
public class CargoMovementReportDto implements Serializable, Identifiable<UUID>, DocumentInfo {
    @EqualsAndHashCode.Include
    UUID id;
    ApprovalStatus approvalStatus;
    TransshipmentActTypeDto actType;
    TransferStatus transferStatus;
    TransferStatus additionalDocumentsTransferStatus;
    TransferStatus transportEventDatesStatus;
    ReportDataType dataType;
    ShipmentConditionDto shipmentCondition;
    String shipmentConditionName;
    RouteTelegramNumberReportDto routeTelegramNumbers;
    String number;
    LocalDate date;
    LocalDate arrivalDate;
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
    ChildDocumentsReportDto childDocumentsReport;
    BigDecimal documentValue;
    BigDecimal grossVolume;
    BigDecimal gostVolume;
    BigDecimal barrelVolume;
    String externalCode;
    /**
     * Поле отображает: <br/>
     * 1) Отклонение при сливе для отгрузки с НПЗ и отгрузки с узла. <br/>
     * 2) Остаток для приема на узле. <br/>
     * Расчет по формуле: Масса, т - сумма Масс позиций следующего плеча.
     */
    BigDecimal drainDeviation;
    /**
     * Поле отображает процент отклонения при сливе: <br/>
     * Используется для режимов отчета отгрузка с НПЗ и отгрузка с узла. <br/>
     * Расчет по формуле: 100% * (Отклонение при сливе / Масса нетто документа)
     */
    BigDecimal drainDeviationPercent;
    /**
     * Поле отображает отклонение от предыдущего плеча. <br/>
     * Используется в режиме отчета "Прием на узле".
     */
    BigDecimal previousShoulderDeviation;
    LoadingOrdersReportDto loadingOrders;
    StampDatesReportDto stampDates;
    String contractNumber;
    String salesContractNumbers;
    String purchaseContractNumbers;
    NominationPositionsReportDto nominationPositions;
    MassComparisonStatus massComparisonStatus;
    boolean hasExternalLinkedDocuments;

    boolean selected;

    public boolean canBeDeleted() {
        return !deleted
                && !hasLinkedDocuments
                && approvalStatus == ApprovalStatus.DRAFT;
    }
}
