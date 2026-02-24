package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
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
import java.util.List;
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
    MaterialTechnicalResourceDto materialTechnicalResource;
    Operation operation;
    BigDecimal volume;
    String vehicleNumber;
    RouteNodeDto operationPoint;
    RouteNodeDto destinationPoint;
    List<RouteNodeDto> shipmentPoints;
    List<CounterpartyDto> manufacturers;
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
     * Поле отображает остаток для приема на узле <br/>
     * Расчет по формуле: Масса, т - сумма Масс позиций следующего плеча.
     */
    BigDecimal remains;
    /**
     * Поле отображает отклонение при сливе для отгрузки с НПЗ и отгрузки с узла. <br/>
     * Расчет по формуле: Масса, т - сумма Масс позиций следующего плеча. <br/>
     * Значение заполняется только в случае, если у документа существует хотя бы один не удалённый дочерний документ.
     */
    BigDecimal drainDeviation;
    /**
     * Поле отображает процент отклонения при сливе для отгрузки с НПЗ и отгрузки с узла. <br/>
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
    List<CounterpartyDto> buyers;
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
