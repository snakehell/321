package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.operations.OperationService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.InstructionType;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActDataProvider {

    private static final String TRANSSHIPMENT_ACTS = "com.icicall.lukoil.superproject.application.TransshipmentActs";

    TransshipmentActTypeService transshipmentActTypeService;
    OperationService operationService;
    TransportHubService transportHubService;
    ShipmentConditionService shipmentConditionService;
    InventoryService inventoryService;

    @Getter
    String defaultNumber;

    public TransshipmentActDataProvider(TransshipmentActTypeService transshipmentActTypeService,
                                        OperationService operationService,
                                        TransportHubService transportHubService,
                                        ShipmentConditionService shipmentConditionService,
                                        InventoryService inventoryService,
                                        UomService uomService) {
        this.transshipmentActTypeService = transshipmentActTypeService;
        this.operationService = operationService;
        this.transportHubService = transportHubService;
        this.shipmentConditionService = shipmentConditionService;
        this.inventoryService = inventoryService;

        defaultNumber = ResourceBundle.getBundle(TRANSSHIPMENT_ACTS)
                .getString("withoutNumber");
    }

    public TransshipmentActDto createAcceptanceToCommissionDocument(TransshipmentActDto transshipmentAct) {
        TransshipmentActTypeSearchCriteria searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.COMMISSION_ACCEPTANCE)
                .build();
        TransshipmentActTypeDto transshipmentActType = transshipmentActTypeService.getAll(searchCriteria)
                .stream()
                .findAny()
                .orElseThrow(() -> new NoSuchElementException("Transshipment act type not found by action type:"
                        + ActionType.COMMISSION_ACCEPTANCE));

        TransshipmentActDto acceptanceToCommissionDocument = TransshipmentActDto.builder()
                .actType(transshipmentActType)
                .cargoType(transshipmentAct.getCargoType())
                .material(transshipmentAct.getMaterial())
                .shipmentCondition(transshipmentAct.getShipmentCondition())
                .number(getDefaultNumber())
                .tanker(transshipmentAct.getTanker())
                .date(transshipmentAct.getDate())
                .transshipmentPoint(transshipmentAct.getTransshipmentPoint())
                .approvalStatus(ApprovalStatus.APPROVED)
                .approvalStatusTimestamp(Instant.now())
                .amount(transshipmentAct.getAmount())
                .additionalAmounts(transshipmentAct.getAdditionalAmounts())
                .build();

        List<TransshipmentActPositionDto> acceptanceToCommissionPositions =
                createActPositions(acceptanceToCommissionDocument, transshipmentAct);

        acceptanceToCommissionDocument.setPositions(acceptanceToCommissionPositions);

        acceptanceToCommissionDocument.setOperation(getTransshipmentActOperation(acceptanceToCommissionDocument));

        return acceptanceToCommissionDocument;
    }

    public TransshipmentActDto createPipeAcceptanceAct(TransshipmentActDto transshipmentAct) {
        ShipmentConditionDto shipmentCondition = shipmentConditionService.getByCode(PIPE);

        TransshipmentActTypeSearchCriteria searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .shipmentCondition(shipmentCondition)
                .build();
        TransshipmentActTypeDto transshipmentActType = transshipmentActTypeService.getAll(searchCriteria)
                .stream()
                .findAny()
                .orElseThrow(() -> new NoSuchElementException("Transshipment act type not found by action type:"
                        + ActionType.RECEIPT));

        PlanBatchDto planBatch = transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .findFirst()
                .map(TransshipmentActPositionDto::getPlanBatch)
                .get();

        String documentNumber = extractField(planBatch.getShippingDocument(),
                ShippingDocumentDto::getRouteTelegramNumber);
        if (StringUtils.isBlank(documentNumber)) {
            documentNumber = String.valueOf(planBatch.getId());
        }

        RouteNodeDto transshipmentPoint = transportHubService.findTransshipmentUnitFor(
                        transshipmentAct.getTransshipmentPoint(),
                        PIPE,
                        CargoType.OIL)
                .orElseGet(transshipmentAct::getTransshipmentPoint);

        TransshipmentActDto pipeAcceptanceAct = TransshipmentActDto.builder()
                .actType(transshipmentActType)
                .deliveryDate(transshipmentAct.getDeliveryDate() == null
                        ? transshipmentAct.getDate()
                        : transshipmentAct.getDeliveryDate())
                .cargoType(CargoType.OIL)
                .material(transshipmentAct.getMaterial())
                .shipmentCondition(shipmentCondition)
                .number(documentNumber)
                .date(transshipmentAct.getDate())
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(transshipmentPoint)
                .approvalStatus(ApprovalStatus.APPROVED)
                .approvalStatusTimestamp(Instant.now())
                .amount(transshipmentAct.getAmount())
                .additionalAmounts(transshipmentAct.getAdditionalAmounts())
                .build();

        List<TransshipmentActPositionDto> pipeAcceptanceActPositions =
                createActPositions(pipeAcceptanceAct, transshipmentAct);

        pipeAcceptanceAct.setPositions(pipeAcceptanceActPositions);
        pipeAcceptanceAct.setVolumeWeightRecalculationParams(
                createVolumeWeightRecalculationParams(transshipmentAct.getVolumeWeightRecalculationParams()));

        pipeAcceptanceAct.setOperation(getTransshipmentActOperation(pipeAcceptanceAct));

        return pipeAcceptanceAct;
    }

    public Operation getTransshipmentActOperation(TransshipmentActDto transshipmentActDto) {
        List<Operation> operations = transshipmentActDto.getPositions()
                .stream()
                .map(p -> p.getPlanBatch() == null
                        ? null
                        : p.getPlanBatch().getBusinessOperation().getId())
                .distinct()
                .map(id ->
                        operationService.getOperationByActionType(transshipmentActDto.getActType().getActionType(), id))
                .distinct()
                .collect(Collectors.toList());

        if (operations.size() > 1) {
            throw new IllegalArgumentException("Incompatible operations in transshipment acts");
        }

        return operations.get(0);
    }

    public TransshipmentActPositionDto buildPositionBySurplus(InventorySurplusBalanceDto inventoryPositionBalance) {
        var surplusData = inventoryPositionBalance.getSurplusData();

        var inventorySurplus = inventoryService.get(surplusData.getInventoryId());
        var inventoryPositionSurplus = inventorySurplus.getPositions()
                .stream()
                .filter(pos -> Objects.equals(surplusData.getInventoryPositionId(), pos.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty inventory position"));

        // Приравниваем излишек инвентаризации к акту приема для корректной сортировки строк в FIFO-таблице
        TransshipmentActDto stubSurplusAct = TransshipmentActDto.builder()
                .number(buildInventoryStubActNumber(inventorySurplus.getNumber(), inventoryPositionSurplus.getNumber()))
                .date(inventorySurplus.getDate())
                .material(inventoryPositionSurplus.getMaterial())
                .transshipmentPoint(inventorySurplus.getTransshipmentPoint())
                .build();

        // В позицию акта записываем данные позиции инвентаризации и ее доступного объема,
        // в роли "предыдущего" ставим акт приема из излишка
        return TransshipmentActPositionDto.builder()
                .previousTransshipmentAct(stubSurplusAct)
                .inventorySurplus(inventorySurplus)
                .inventoryPositionSurplus(inventoryPositionSurplus)
                .amount(AmountDto.builder()
                        .uom(inventoryPositionSurplus.getAmount().getUom())
                        .value(inventoryPositionBalance.getBalance())
                        .build())
                .build();
    }

    /**
     * Метод строит сущность акта на основании позиции излишка. <br/>
     * Нужен для приравнивания излишка инвентаризации текущей позиции к акту приема предыдущего плеча
     * для сортировки позиций при подборе по FIFO объемов автодорожных накладных.
     */
    public TransshipmentActDto buildPreviousActFromSurplus(InventoryPositionDto inventoryPosition) {
        InventoryDto inventory = inventoryPosition.getInventory();

        return TransshipmentActDto.builder()
                .id(null)
                .number(buildInventoryStubActNumber(inventory.getNumber(), inventoryPosition.getNumber()))
                .date(inventory.getDate())
                .material(inventoryPosition.getMaterial())
                .build();
    }

    public TransshipmentActPositionDto createTailPosition(TransshipmentActPositionDto headPosition,
                                                          TransshipmentActDto act,
                                                          BigDecimal value) {
        AmountDto amount = AmountDto.builder()
                .uom(headPosition.getAmount().getUom())
                .value(value)
                .build();

        return TransshipmentActPositionDto.builder()
                .planBatch(headPosition.getPlanBatch())
                .transshipmentAct(act)
                .previousTransshipmentAct(headPosition.getTransshipmentAct())
                .shipment(headPosition.getShipment())
                .containerNumber(headPosition.getContainerNumber())
                .inventorySurplus(headPosition.getInventorySurplus())
                .inventoryPositionSurplus(headPosition.getInventoryPositionSurplus())
                .customsCargoDeclaration(headPosition.getCustomsCargoDeclaration())
                .amount(amount)
                .build();
    }

    public AdditionalDocumentDto buildAdditionalDocument(AdditionalDocumentType documentType,
                                                         String number,
                                                         LocalDate date,
                                                         LocalDate stampDate) {
        return AdditionalDocumentDto.builder()
                .type(documentType)
                .number(number)
                .date(date)
                .stampDate(stampDate)
                .build();
    }

    public AdditionalDocumentDto buildCargoManifestStampDate(LocalDate stampDate) {
        return buildAdditionalDocument(CARGO_MANIFEST_STAMP_DATE,
                getDefaultNumber(),
                stampDate,
                stampDate);
    }

    public void addCertificateOfOriginAdditionalDocument(TransshipmentActDto transshipmentAct) {
        boolean certificateOfOriginAdditionalDocumentExists = transshipmentAct.getAdditionalDocuments()
                .stream()
                .map(AdditionalDocumentDto::getType)
                .anyMatch(AdditionalDocumentType.CERTIFICATE_OF_ORIGIN::equals);

        if (!certificateOfOriginAdditionalDocumentExists) {
            Integer originalsNumber = resolveOriginalsNumber(transshipmentAct);

            if (originalsNumber == null) {
                return;
            }

            AdditionalDocumentDto additionalDocument = AdditionalDocumentDto.builder()
                    .type(AdditionalDocumentType.CERTIFICATE_OF_ORIGIN)
                    .number(getDefaultNumber())
                    .date(transshipmentAct.getDate())
                    .originalsNumber(originalsNumber)
                    .build();

            transshipmentAct.getAdditionalDocuments().add(additionalDocument);
        }
    }

    public Integer resolveOriginalsNumber(TransshipmentActDto transshipmentAct) {
        val tankerloadPositions = transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .map(TransshipmentActPositionDto::getTankerloadPosition)
                .filter(Objects::nonNull)
                .filter(t -> !t.isDeleted())
                .collect(Collectors.toList());

        Integer originalsNumber = null;

        if (CollectionUtils.isEmpty(tankerloadPositions)) {
            return null;
        }

        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            val originalsNumbers = tankerloadPositions.stream()
                    .map(TankerloadPositionDto::getLoadingInstruction)
                    .filter(Objects::nonNull)
                    .map(LoadingInstructionDto::getDocuments)
                    .flatMap(Collection::stream)
                    .filter(t -> t.getLoadingInstructionDocumentType().getInstructionType()
                            == InstructionType.CERTIFICATE_OF_ORIGIN)
                    .map(LoadingInstructionDocumentDto::getOriginalsNumber)
                    .collect(Collectors.toSet());

            if (originalsNumbers.size() == 1) {
                val foundNumber = originalsNumbers.iterator().next();

                if (foundNumber < 1) {
                    return null;
                }
                originalsNumber = foundNumber;
            }
        }

        if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
            val originalsNumbers = tankerloadPositions.stream()
                    .map(TankerloadPositionDto::getTankerload)
                    .map(TankerloadDto::getOriginalCertificatesNumber)
                    .collect(Collectors.toSet());

            if (originalsNumbers.size() == 1) {
                originalsNumber = originalsNumbers.iterator().next();
            }
        }

        return originalsNumber;
    }

    private List<TransshipmentActPositionDto> createActPositions(TransshipmentActDto act,
                                                                 TransshipmentActDto baseAct) {
        return baseAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .map(p -> TransshipmentActPositionDto.builder()
                        .transshipmentAct(act)
                        .primaryPosition(p.isPrimaryPosition())
                        .planBatch(p.getPlanBatch())
                        .amount(p.getAmount())
                        .additionalAmounts(p.getAdditionalAmounts())
                        .build())
                .collect(Collectors.toList());
    }

    private List<VolumeWeightRecalculationParamDto> createVolumeWeightRecalculationParams(
            List<VolumeWeightRecalculationParamDto> volumeWeightRecalculationParams) {
        return volumeWeightRecalculationParams.stream()
                .map(baseParam -> VolumeWeightRecalculationParamDto.builder()
                        .qualityIndicator(baseParam.getQualityIndicator())
                        .stringValue(baseParam.getStringValue())
                        .value(baseParam.getValue())
                        .uom(baseParam.getUom())
                        .build())
                .collect(Collectors.toList());
    }

    private String buildInventoryStubActNumber(String inventoryNumber, String inventoryPositionNumber) {
        final String inventoryStubActNumberFormat = "%s (%s)";
        return String.format(inventoryStubActNumberFormat, inventoryNumber, inventoryPositionNumber);
    }
}
