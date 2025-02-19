package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.customcargodeclarations.LinkedCustomCargoDeclarationQuery;
import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedDocumentsDataQuery;
import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.application.inventories.AvailableSurplusVolumeFindQuery;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.operations.OperationService;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionHasLinkedActPositionsQuery;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositions;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.application.volumeweightrecalculationparams.VolumeWeightRecalculationParamMapper;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.PreviousStageTransshipmentActData;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionComparatorProvider;
import com.icicall.lukoil.superproject.common.utils.PlanBatchTypeUtils;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.LinkedCustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.InstructionType;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActComparatorProvider;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfoSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.AvailableDistribution;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPositionShipmentStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPositionCode;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.application.utils.Constants.WITHOUT_NUMBER;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.utils.Constants.HUNDRED;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActService {
    TransshipmentActs transshipmentActs;
    TankerloadPositions tankerloadPositions;
    InspectorPermissionsService inspectorPermissionsService;
    RequestedEntitiesFindQuery<TransshipmentActPosition> requestedPositionsFindQuery;
    RequestedEntitiesFindQuery<TransshipmentAct> requestedActsFindQuery;
    IntegrationResponseProcessableCheckQuery<TransshipmentAct> integrationResponseProcessableCheckQuery;
    IntegrationRequestHistoryQuery<TransshipmentAct> integrationRequestHistoryQuery;
    PreviousStageTransshipmentActFindQuery previousStageDispatchTransshipmentActFindQuery;
    VolumeWeightRecalcParamFindByAdditionalDocumentQuery volumeWeightRecalcParamFindByAdditionalDocumentQuery;
    AlreadyReceivedTransshipmentActsFindQuery alreadyReceivedTransshipmentActsFindQuery;
    TransshipmentActsHasLinkedDocumentsQuery transshipmentActsHasLinkedDocumentsQuery;
    AvailableSurplusVolumeFindQuery availableSurplusVolumeFindQuery;
    TransshipmentActChooserSearchQuery transshipmentActChooserSearchQuery;
    TankerloadPositionHasLinkedActPositionsQuery tankerloadPositionHasLinkedActPositionsQuery;
    ActsDistributionInfoQuery actsDistributionInfoQuery;
    HeadActPositionShippedVolumeCalculationQuery headActPositionShippedVolumeCalculationQuery;
    TransshipmentActMapper mapper;
    IntegrationRequestService integrationRequestService;
    OperationService operationService;
    TransshipmentActTypeService transshipmentActTypeService;
    TransportHubService transportHubService;
    ShipmentConditionService shipmentConditionService;
    ShipmentService shipmentService;
    TransshipmentActAdditionalDocumentsChangesTracker transshipmentActAdditionalDocumentsChangesTracker;
    InventoryService inventoryService;
    UomService uoms;
    ExternalLinkedDocumentsDataQuery externalLinkedDocumentsDataQuery;
    LinkedCustomCargoDeclarationQuery linkedCustomCargoDeclarationQuery;

    TransshipmentActPositionMapper positionMapper;
    VolumeWeightRecalculationParamMapper volumeWeightRecalculationParamMapper;

    public List<TransshipmentActDto> getActs(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.getActs(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<TransshipmentActChooserDto> getChooserActs(@NotNull TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActChooserSearchQuery.perform(searchCriteria);
    }

    public TransshipmentActDto get(UUID id) {
        return mapper.mapToDto(transshipmentActs.get(id));
    }

    //TODO: refactor saving + validation???
    @Transactional
    public void saveActsChain(@NonNull Collection<TransshipmentActDto> receipts,
                              @NonNull Collection<TransshipmentActDto> dispatches) {
        receipts.forEach(a -> save(mapper.mapToEntity(a), Collections.emptySet()));
        dispatches.forEach(a -> save(mapper.mapToEntity(a), Collections.emptySet()));
    }

    @Transactional
    public TransshipmentAct save(TransshipmentAct transshipmentAct) {
        return save(transshipmentAct, Collections.emptySet());
    }

    /**
     * Метод сохраняет переданный акт и обновляет статусы связанных с ним позиций номинации.
     * @param  transshipmentAct Акт, который необходимо сохранить
     * @param  tankerloadPositionsBeforeSave Список позиций номинации до сохранения (возможно удаленные)
     * @return Сохраненный акт
     */
    private TransshipmentAct save(TransshipmentAct transshipmentAct,
                                  Set<TankerloadPosition> tankerloadPositionsBeforeSave) {
        // Обновляем статусы связанных позиций номинации,
        // если сохраняем документ с типом Коносамент и грузом Нефть
        if (transshipmentAct.getCargoType()
                    == com.icicall.lukoil.superproject.domain.main.enums.CargoType.OIL
                && isBillOfLadingDocumentType(transshipmentAct)) {

            // Сохраняем акт
            TransshipmentAct savedEntity = transshipmentActs.add(transshipmentAct);

            // Получаем список позиций номинации помеченных на удаление
            var deleted = savedEntity.getPositions()
                    .stream()
                    .filter(TransshipmentActPosition::isDeleted)
                    .map(TransshipmentActPosition::getTankerloadPosition)
                    .collect(Collectors.toList());

            var actId = savedEntity.getId();

            // Получаем список позиций номинации которые мы сохранили только что
            var tankerloadPositionsAfterSave = tankerloadPositions.getPositionsByTransshipmentAct(actId);

            var requiredForProcessing = new HashSet<>(tankerloadPositionsAfterSave);
            requiredForProcessing.addAll(tankerloadPositionsBeforeSave);

            requiredForProcessing.stream()
                    .peek(p -> {
                        // Если позиция номинации присутствует в списке после или ссылается на другой акт,
                        // ставим ей статус "Отгружен"
                        // Иначе: позиция номинации больше не ссылается ни на один акт,
                        // ставим ей статус "Не определен"
                        if (tankerloadPositionsAfterSave.contains(p)
                                || tankerloadPositionHasLinkedActPositionsQuery.perform(p.getId(), actId)) {

                            p.setTankerloadPositionShipmentStatus(TankerloadPositionShipmentStatus.LOADED);
                        } else {
                            p.setTankerloadPositionShipmentStatus(TankerloadPositionShipmentStatus.UNSPECIFIED);
                        }

                        // Если позиция номинации помечена на удаление и не ссылается ни на один акт,
                        // ставим ей статус "Не определен"
                        if (deleted.contains(p)
                                && !tankerloadPositionHasLinkedActPositionsQuery.perform(p.getId(), actId)) {

                            p.setTankerloadPositionShipmentStatus(TankerloadPositionShipmentStatus.UNSPECIFIED);
                        }
                    })
                    .forEach(tankerloadPositions::add);

            return savedEntity;
        }

        return transshipmentActs.add(transshipmentAct);
    }

    @Transactional
    public TransshipmentActPositionCode save(TransshipmentActPositionCode transshipmentActPositionCode) {
        return transshipmentActs.add(transshipmentActPositionCode);
    }

    @Transactional
    public RequestResult<TransshipmentActDto> save(TransshipmentActDto transshipmentActDto, String userCompanyId) {
        return save(transshipmentActDto, ExecutionContext.of(userCompanyId));
    }

    RequestResult<TransshipmentActDto> save(TransshipmentActDto transshipmentActDto,
                                            ExecutionContext executionContext) {
        val userCompanyId = executionContext.getUserCompanyId();

        String validationMessage = validate(transshipmentActDto, userCompanyId);

        if (!StringUtils.isBlank(validationMessage)) {
            return RequestResult.buildFailureRequestResult(transshipmentActDto, validationMessage);
        }

        TransshipmentActDto stored = get(transshipmentActDto.getId());
        boolean needToUpAdditionalDocumentsVersion = transshipmentActAdditionalDocumentsChangesTracker.isModified(
                transshipmentActAdditionalDocumentsChangesTracker.get(transshipmentActDto),
                transshipmentActAdditionalDocumentsChangesTracker.get(stored));

        if (needToUpAdditionalDocumentsVersion) {
            transshipmentActDto.setAdditionalDocumentsVersion(Instant.now());
        }

        boolean storedActIsDeleted = extractField(stored, p -> p.getPositions()
                .stream()
                .allMatch(TransshipmentActPositionDto::isDeleted), false);

        if (isActDeleted(transshipmentActDto) && !storedActIsDeleted
                && hasEverBeenIntegrated(transshipmentActDto.getId())) {

            transshipmentActDto.setApprovalStatus(ApprovalStatus.APPROVED);
        }

        ApprovalStatus currentApprovalStatus = extractField(stored, TransshipmentActDto::getApprovalStatus);
        ApprovalStatus changedApprovalStatus = transshipmentActDto.getApprovalStatus();
        boolean statusChanged = currentApprovalStatus != changedApprovalStatus;

        if (statusChanged) {
            Instant currentTimestamp = Instant.now();
            transshipmentActDto.setApprovalStatusTimestamp(currentTimestamp);
            transshipmentActDto.setAdditionalDocumentsVersion(currentTimestamp);
        }

        boolean statusChangedToApproval = statusChanged && changedApprovalStatus == ApprovalStatus.APPROVED;
        boolean everBeenApproved = hasEverBeenApproved(transshipmentActDto.getId());

        transshipmentActDto.setOperation(getTransshipmentActOperation(transshipmentActDto));

        if (statusChangedToApproval) {
            if (transshipmentActDto.getCargoType() == CargoType.OIL
                    && isNeedToCreatePipeAcceptanceAct(transshipmentActDto)) {

                TransshipmentActDto pipeAcceptanceAct = createPipeAcceptanceAct(transshipmentActDto);
                TransshipmentActDto savedPipeAcceptanceAct =
                        mapper.mapToDto(transshipmentActs.add(mapper.mapToEntity(pipeAcceptanceAct)));

                exportTransshipmentAct(savedPipeAcceptanceAct, executionContext.getExportDelay());

                getActUndeletedPositions(transshipmentActDto)
                        .forEach(p -> p.setPreviousTransshipmentAct(pipeAcceptanceAct));
            }

            if (!everBeenApproved && isNecessaryToCreateCertificateOfOriginAdditionalDocument(transshipmentActDto)) {
                createCertificateOfOriginAdditionalDocument(transshipmentActDto);
            }
        }

        // Если тип документа Коносамент по Нефти - получаем связанные с ним
        // позиции номинации, хранящиеся в БД в данный момент
        Set<TankerloadPosition> tankerloadPositionsBeforeSave = transshipmentActDto.getCargoType() == CargoType.OIL
                && isBillOfLadingDocumentType(transshipmentActDto)
                    ? tankerloadPositions.getPositionsByTransshipmentAct(transshipmentActDto.getId())
                    : Collections.emptySet();

        TransshipmentActDto saved =
                mapper.mapToDto(save(mapper.mapToEntity(transshipmentActDto), tankerloadPositionsBeforeSave));

        if (statusChangedToApproval) {
            exportTransshipmentAct(saved, executionContext.getExportDelay());

            if (!CollectionUtils.isEmpty(saved.getAdditionalDocuments())) {
                exportTransshipmentActAdditionalInfo(saved, executionContext.getExportDelay());
            }

            if ((transshipmentActDto.getShipmentCondition().isRailway()
                    || transshipmentActDto.getShipmentCondition().isSea()
                    || transshipmentActDto.getShipmentCondition().isPipe())
                    && transshipmentActDto.getOperation() == Operation.RECEIPT
                    && !isActDeleted(transshipmentActDto)
                    && isAllPositionsMatchPredicate(transshipmentActDto,
                                                    TransshipmentActPositionDto::getPlanBatch,
                                                    this::isCommissionOilWithoutTransportation)) {

                if (!everBeenApproved) {
                    TransshipmentActDto acceptanceToCommissionDocument =
                            createAcceptanceToCommissionDocument(transshipmentActDto);

                    TransshipmentActDto savedAcceptanceDocument = mapper.mapToDto(transshipmentActs.add(
                            mapper.mapToEntity(acceptanceToCommissionDocument)));

                    exportTransshipmentAct(savedAcceptanceDocument, executionContext.getExportDelay());
                } else {
                    return RequestResult.buildSuccessRequestResult(saved, "checkRelatedAcceptanceDocument");
                }
            }
        }
        return RequestResult.buildSuccessRequestResult(saved);
    }

    private boolean isNecessaryToCreateCertificateOfOriginAdditionalDocument(TransshipmentActDto transshipmentAct) {
        boolean certificateOfOriginAdditionalDocumentExists = transshipmentAct.getAdditionalDocuments()
                .stream()
                .map(AdditionalDocumentDto::getType)
                .anyMatch(AdditionalDocumentType.CERTIFICATE_OF_ORIGIN::equals);

        return !certificateOfOriginAdditionalDocumentExists
                && matchesCertificateOfOriginTypeCondition(transshipmentAct);
    }

    public boolean matchesCertificateOfOriginTypeCondition(TransshipmentActDto act) {
        return act != null
                && act.getCargoType() != CargoType.GAS_CONDENSATE
                && act.getActType().isBillOfLading();
    }

    private void createCertificateOfOriginAdditionalDocument(TransshipmentActDto transshipmentAct) {
        Integer originalsNumber = resolveOriginalsNumber(transshipmentAct);

        if (originalsNumber == null) {
            return;
        }

        AdditionalDocumentDto additionalDocument = AdditionalDocumentDto.builder()
                .type(AdditionalDocumentType.CERTIFICATE_OF_ORIGIN)
                .number(WITHOUT_NUMBER)
                .date(transshipmentAct.getDate())
                .originalsNumber(originalsNumber)
                .build();

        transshipmentAct.getAdditionalDocuments().add(additionalDocument);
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

    private String validate(TransshipmentActDto transshipmentAct, String userCompanyId) {
        if (!inspectorPermissionsService.isActMatchForPermissions(transshipmentAct, userCompanyId)) {
            return "thereAreNoSuitablePermissionsToCreateThisAct";
        }

        if (transshipmentAct.getCargoType() == CargoType.OIL
                && !actHasDensity20(transshipmentAct)
                && !isActDeleted(transshipmentAct)
                && !isPositionBarrelEqualsActBarrel(transshipmentAct)) {
            return "actsVolumeBarrelIsNotEqualToPositionsVolumeBarrelSum";
        }

        if (transshipmentAct.getActType().getActionType() != ActionType.RECEIPT) {
            return null;
        }

        if (!transshipmentAct.getShipmentCondition().isPipe() && !transshipmentAct.getActType().isOutside()) {
            if (isAllPositionsMustFillPreviousAct(transshipmentAct)
                    && isThereAnyPositionWithEmptyPreviousAct(transshipmentAct)) {
                return "allPositionsDocumentMustHaveFilledPreviousTransshipmentAct";
            }

            if (isPresentPreviousActInAnyTransshipmentActWithReceiptType(transshipmentAct)) {
                return "transshipmentActWasAlreadyReceived";
            }
        }

        if (transshipmentAct.getShipmentCondition().isPipe()
                && isOppositeTypeActPresent(transshipmentAct)
                && isThereAnyPositionWithEmptyPreviousAct(transshipmentAct)) {
            return "allPositionsDocumentMustHaveFilledPreviousTransshipmentAct";
        }

        return null;
    }

    private boolean actHasDensity20(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getVolumeWeightRecalculationParams()
                .stream()
                .anyMatch(vol -> vol.getQualityIndicator() == OilQualityIndicator.DENSITY_20);
    }

    /**
     * Данная проверка действительна только для не удаленных актов.
     */
    private boolean isPositionBarrelEqualsActBarrel(TransshipmentActDto transshipmentAct) {
        BigDecimal actBarrel = transshipmentAct.getAdditionalAmounts()
                .stream()
                .filter(amount -> Objects.equals(KsssCodeConstants.Uom.BARREL, amount.getUom().getCode()))
                .map(AmountDto::getValue)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        return transshipmentAct.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .flatMap(pos -> pos.getAdditionalAmounts().stream())
                .filter(amount -> Objects.equals(KsssCodeConstants.Uom.BARREL, amount.getUom().getCode()))
                .map(AmountDto::getValue)
                .reduce(actBarrel, BigDecimal::subtract)
                .signum() == 0;
    }

    private boolean isOppositeTypeActPresent(TransshipmentActDto transshipmentAct) {
        var shipmentIds = getActUndeletedPositions(transshipmentAct)
                .map(TransshipmentActPositionDto::getShipment)
                .filter(Objects::nonNull)
                .map(ShipmentDto::getId)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(shipmentIds)) {
            return false;
        }

        return shipmentService.oppositeActPositionsExist(shipmentIds, false);
    }

    /**
     * Метод определяет, должны ли все позиции Первичного документа иметь заполненное поле
     * предыдущего плеча в {@link TransshipmentActPositionDto}.
     *
     * @return true - если был найден существующий Первичный документ с типом Акт-приема
     *         у которого позиция хранит отгрузку из коллекции {@code shipmentIds}
     *         и где поле {@code previousTransshipmentAct} == null в найденном документе <br>
     *         иначе false
     */
    private boolean isAllPositionsMustFillPreviousAct(TransshipmentActDto transshipmentAct) {
        var shipmentIds = getActUndeletedPositions(transshipmentAct)
                .map(TransshipmentActPositionDto::getShipment)
                .filter(Objects::nonNull)
                .map(ShipmentDto::getId)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(shipmentIds)) {
            return false;
        }

        var searchCriteria = TransshipmentActSearchCriteria.builder()
                .transshipmentFromShipment(true)
                .actionType(ActionType.RECEIPT)
                .cargoType(CargoType.OIL_PRODUCT)
                .shipmentIds(shipmentIds)
                .onlyActive(true)
                .excludedTransshipmentActId(transshipmentAct.getId())
                .build();

        var receiptActs = getActs(searchCriteria);

        if (CollectionUtils.isEmpty(receiptActs)) {
            return false;
        }

        return receiptActs.stream()
                .anyMatch(ra -> isAllPositionsMatchPredicate(ra,
                        Function.identity(),
                        this::isEmptyPreviousTransshipmentAct));
    }

    private boolean isEmptyPreviousTransshipmentAct(TransshipmentActPositionDto position) {
        return position.getPreviousTransshipmentAct() == null;
    }

    private boolean isThereAnyPositionWithEmptyPreviousAct(TransshipmentActDto transshipmentAct) {
        return getActUndeletedPositions(transshipmentAct)
                .anyMatch(this::isEmptyPreviousTransshipmentAct);
    }

    /**
     * Метод пытается найти акты приема у которых позиции имеют хотя бы одно указанное предыдущее плечо из списка
     * предыдущих плеч {@code prevActIds} с типом DISPATCH у сохраняемого акта приема.
     * @param transshipmentAct Сохраняемый Акт приема
     * @return true - если был найден хотя бы один акт
     *         в котором указано предыдущее плечо из списка {@code prevActIds},
     *         иначе false
     */
    private boolean isPresentPreviousActInAnyTransshipmentActWithReceiptType(TransshipmentActDto transshipmentAct) {
        var prevActIds = getActUndeletedPositions(transshipmentAct)
                .map(TransshipmentActPositionDto::getPreviousTransshipmentAct)
                .filter(Objects::nonNull)
                .map(TransshipmentActDto::getId)
                .collect(Collectors.toSet());

        var searchCriteria = TransshipmentActSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .excludedTransshipmentActId(transshipmentAct.getId())
                .previousActIds(prevActIds)
                .build();

        return alreadyReceivedTransshipmentActsFindQuery.perform(searchCriteria);
    }

    private boolean isNeedToCreatePipeAcceptanceAct(TransshipmentActDto transshipmentAct) {
        return isBillOfLadingDocumentType(transshipmentAct)
                && !isActDeleted(transshipmentAct)
                && isAllPositionsMatchPredicate(transshipmentAct,
                                                TransshipmentActPositionDto::getPlanBatch,
                                                PlanBatchTypeUtils::isCommissionOilWithTransportationBySea)
                && isAllPositionsMatchPredicate(transshipmentAct,
                                                Function.identity(),
                                                this::isEmptyPreviousTransshipmentAct);
    }

    private <T> boolean isAllPositionsMatchPredicate(TransshipmentActDto transshipmentAct,
                                                     Function<TransshipmentActPositionDto, T> mapper,
                                                     Predicate<T> predicate) {
        return getActUndeletedPositions(transshipmentAct)
                .map(mapper)
                .allMatch(predicate);
    }

    private boolean isCommissionOilWithoutTransportation(PlanBatchDto planBatch) {
        return planBatch != null
                && planBatch.getPlanBatchType() == COMMISSION_OIL_WITHOUT_TRANSPORTATION;
    }

    private boolean isBillOfLadingDocumentType(TransshipmentActDto transshipmentAct) {
        return transshipmentAct != null
                && transshipmentAct.getActType().getActionType() == ActionType.DISPATCH
                && !transshipmentAct.getActType().isOutside()
                && transshipmentAct.getShipmentCondition().isSea();
    }

    private boolean isBillOfLadingDocumentType(TransshipmentAct transshipmentAct) {
        return transshipmentAct != null
                && transshipmentAct.getActType().getActionType()
                    == com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType.DISPATCH
                && !transshipmentAct.getActType().isOutside()
                && transshipmentAct.getShipmentCondition().getCode().equals(SEA);
    }

    private TransshipmentActDto createPipeAcceptanceAct(TransshipmentActDto transshipmentAct) {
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

        PlanBatchDto planBatch = getActUndeletedPositions(transshipmentAct)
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

    private List<TransshipmentActPositionDto> createActPositions(TransshipmentActDto act,
                                                                 TransshipmentActDto baseAct) {
        return getActUndeletedPositions(baseAct)
                .map(p -> TransshipmentActPositionDto.builder()
                        .transshipmentAct(act)
                        .primaryPosition(p.isPrimaryPosition())
                        .planBatch(p.getPlanBatch())
                        .amount(p.getAmount())
                        .additionalAmounts(p.getAdditionalAmounts())
                        .build())
                .collect(Collectors.toList());
    }

    private Stream<TransshipmentActPositionDto> getActUndeletedPositions(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted());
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

    private TransshipmentActDto createAcceptanceToCommissionDocument(TransshipmentActDto transshipmentAct) {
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
                .number(Constants.WITHOUT_NUMBER)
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

    private Operation getTransshipmentActOperation(TransshipmentActDto transshipmentActDto) {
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

    private boolean hasEverBeenApproved(UUID id) {
        return transshipmentActs.hasEverBeenApproved(id);
    }

    public boolean hasEverBeenIntegrated(@NonNull UUID id) {
        return transshipmentActs.hasEverBeenIntegrated(id);
    }

    public Collection<TransshipmentActPosition> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedPositionsFindQuery.perform(integrationRequestId);
    }

    public Optional<TransshipmentAct> findRequestedEntity(@NonNull UUID integrationRequestId) {
        return requestedActsFindQuery.perform(integrationRequestId)
                .stream()
                .findFirst();
    }

    public Collection<TransshipmentAct> getTransshipmentActRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedActsFindQuery.perform(integrationRequestId);
    }

    public Collection<TransshipmentActPosition> getActPositions(@NonNull Collection<String> codes,
                                                                @NonNull EntityCodeType entityCodeType) {
        return transshipmentActs.getActPositions(codes, entityCodeType);
    }

    public Optional<PreviousStageTransshipmentActData> findPreviousStageActData(
            @NonNull UUID transshipmentActPositionId) {
        return previousStageDispatchTransshipmentActFindQuery.perform(transshipmentActPositionId);
    }

    public List<TransshipmentActDto> getActsByTankerloadPositionId(@NonNull UUID tankerloadPositionId) {
        return transshipmentActs.getActsByTankerloadPositionId(tankerloadPositionId)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    @Transactional
    public void updateExternalCode(String positionId, String externalCode) {
        transshipmentActs.handleTransshipmentActPositionCode(positionId, externalCode);
    }

    @Transactional
    public void exportTransshipmentActAdditionalInfo(@NonNull UUID transshipmentActId) {
        TransshipmentActDto transshipmentAct = get(transshipmentActId);
        exportTransshipmentActAdditionalInfo(transshipmentAct, Duration.ZERO);
    }

    private void exportTransshipmentActAdditionalInfo(@NotNull TransshipmentActDto transshipmentAct,
                                                      @NotNull Duration delay) {
        integrationRequestService.post(DataFlow.ACT_ADDITIONAL_DOCUMENTS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return transshipmentAct.getId().toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return transshipmentAct.getAdditionalDocumentsVersion();
                    }
                },
                TransshipmentActIntegrationRequestStatus::new,
                delay);
    }

    private void exportTransshipmentAct(@NotNull TransshipmentActDto transshipmentAct, @NonNull Duration delay) {
        integrationRequestService.post(
                DataFlow.ACTS, transshipmentAct, TransshipmentActIntegrationRequestStatus::new, delay);
    }

    @Transactional
    public void requestExternalLinkedDocuments(@NotNull Collection<UUID> transshipmentActs) {
        try {
            val entities = transshipmentActs.stream()
                    .map(entityId ->
                            new ExportEntity() {
                                @Override
                                public String getEntityId() {
                                    return String.valueOf(entityId);
                                }

                                @Override
                                public Instant getEntityIntegrationVersion() {
                                    return null;
                                }
                            }
                    ).collect(Collectors.toList());
            integrationRequestService.post(DataFlow.ACT_EXTERNAL_LINKED_DOCUMENTS_REQUEST,
                    entities,
                    TransshipmentActIntegrationRequestStatus::new);
        } catch (Exception e) {
            log.error("Failed to post integration request of transshipmentActs with ids = " + transshipmentActs, e);
        }
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public UUID getTransshipmentActIdFor(@NonNull String positionCode) {
        return transshipmentActs.findTransshipmentActIdBy(positionCode, EntityCodeType.OUTBOUND)
                .orElseThrow(() -> new NoSuchElementException("Unknown position code " + positionCode));
    }

    public Collection<RequestHistory> getTransshipmentActRequestHistory(UUID id) {
        Collection<String> positionIds = transshipmentActs.get(id)
                .getPositions()
                .stream()
                .map(p -> extractField(p.getCode(EntityCodeType.OUTBOUND), TransshipmentActPositionCode::getValue))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return integrationRequestHistoryQuery.perform(String.valueOf(id), positionIds, DataFlow.ACTS);
    }

    public Collection<RequestHistory> getAdditionalDocumentsRequestHistory(UUID id) {
        return integrationRequestHistoryQuery.perform(String.valueOf(id), DataFlow.ACT_ADDITIONAL_DOCUMENTS);
    }

    /**
     * Данный метод используется для поиска позиций документов отгрузки по id актов приема, которые являются предыдущим
     * плечом в позициях. Далее данная информация используется для расчета объемов позиций создаваемых документов
     * отгрузки на основе позиций актов приема и найденных позиций.
     *
     * @param actsIds      идентификаторы актов, являющиеся предыдущим плечом
     * @return список позиций "следующих" плеч
     */
    public List<TransshipmentActPositionDto> getNextActsPositions(Set<UUID> actsIds) {
        return transshipmentActs.getNextActsPositions(actsIds)
                .stream()
                .map(positionMapper::mapToDto)
                .collect(Collectors.toList());
    }

    //TODO Refactor this logic to be able to work with search only by additional document
    public List<VolumeWeightRecalculationParamDto> findVolumeWeightRecalcParamsByAdditionalDocument(
            @NonNull UUID excludedActId,
            AdditionalDocumentDto additionalDocument) {
        if (additionalDocument == null) {
            return Collections.emptyList();
        }

        return volumeWeightRecalcParamFindByAdditionalDocumentQuery.perform(
                        excludedActId,
                        additionalDocument.getType().name(),
                        additionalDocument.getNumber(),
                        additionalDocument.getDate())
                .stream()
                .map(volumeWeightRecalculationParamMapper::mapToDto)
                .collect(toList());
    }

    /**
     * Метод удаляет выбранные документы.
     * Удаляемые документы должны соответствовать следующим условиям:
     * <br>
     * - Все выбранные документы со статусом {@link ApprovalStatus#DRAFT};<br>
     * - Все позиции выбранных документов имеют признак
     * {@link TransshipmentActPosition#isDeleted()} равным {@code false};<br>
     * - Все выбранные документы не указаны ни в одной неудаленной позиции в поле Номер документа предыдущего плеча;
     */
    @Transactional
    public RequestStatus markDeleted(@NonNull List<UUID> ids) {
        RequestStatus.RequestStatusBuilder requestStatusBuilder = RequestStatus.builder();

        Set<String> errors = new HashSet<>();

        boolean singleId = ids.size() == 1;

        var acts = transshipmentActs.getActs(TransshipmentActSearchCriteria.builder().ids(ids).build());

        for (TransshipmentAct transshipmentAct : acts) {
            if (transshipmentAct.getApproval().getStatus() != Approval.Status.DRAFT) {
                var errorMsg = singleId
                        ? "needToTransferDocumentToDraftStatus"
                        : "allSelectedDocumentsMustBeDraft";

                errors.add(errorMsg);
            }

            if (isActDeleted(transshipmentAct)) {
                var errorMsg = singleId
                        ? "selectedRecordHasAlreadyBeenDeleted"
                        : "allSelectedDocumentsMustNotBeDeleted";
                errors.add(errorMsg);
            }
        }

        if (hasLinkedDocuments(ids)) {
            var errorMsg = singleId
                    ? "unableToDeleteRecordThereAreRelatedDocuments"
                    : "allSelectedDocumentsMustNotHaveLinkedDocuments";
            errors.add(errorMsg);
        }

        errors.forEach(requestStatusBuilder::withMessage);

        if (!CollectionUtils.isEmpty(errors)) {
            return requestStatusBuilder.failure().build();
        }

        acts.forEach(act -> {
            act.getPositions().forEach(p -> p.setDeleted(true));
            save(act);
        });

        return requestStatusBuilder.success().build();
    }

    @Transactional
    public RequestStatus markDeleted(@NonNull List<UUID> ids, @NonNull String userCompanyId) {
        RequestStatus.RequestStatusBuilder requestStatusBuilder = RequestStatus.builder();

        Set<String> errors = new HashSet<>();

        var acts = transshipmentActs.getActs(TransshipmentActSearchCriteria.builder().ids(ids).build());

        List<TransshipmentAct> unableToDelete = new ArrayList<>();

        for (TransshipmentAct transshipmentAct : acts) {
            if (transshipmentAct.getApproval().getStatus() != Approval.Status.DRAFT) {

                unableToDelete.add(transshipmentAct);
                requestStatusBuilder.withMessage(
                        "unableToDeleteApprovedDocument", List.of(transshipmentAct.getNumber()));
            }

            if (isActDeleted(transshipmentAct)) {

                unableToDelete.add(transshipmentAct);
                requestStatusBuilder.withMessage(
                        "unableToDeleteDeletedDocument", List.of(transshipmentAct.getNumber()));
            }

            if (hasLinkedDocuments(transshipmentAct.getId())) {

                unableToDelete.add(transshipmentAct);
                requestStatusBuilder.withMessage(
                        "unableToDeleteLinkedDocument", List.of(transshipmentAct.getNumber()));
            }
        }

        acts.removeAll(unableToDelete);

        acts.forEach(act -> {
            TransshipmentActDto dto = mapper.mapToDto(act);
            dto.getPositions().forEach(p -> p.setDeleted(true));
            RequestResult<TransshipmentActDto> result = save(dto, userCompanyId);
            if (result.isFailure()) {
                Optional.ofNullable(result.getMessages()).ifPresent(errors::addAll);
            }
        });

        errors.forEach(requestStatusBuilder::withMessage);

        if (!CollectionUtils.isEmpty(errors) || !CollectionUtils.isEmpty(unableToDelete)) {
            return requestStatusBuilder.failure().build();
        }

        return requestStatusBuilder.success().build();
    }

    @Transactional
    public RequestStatus markDeleted(@NonNull UUID id, @NonNull String userCompanyId) {
        return markDeleted(List.of(id), userCompanyId);
    }

    /**
     * Метод проверяет, что у Первичного документа удалены все позиции.
     * @param  transshipmentAct Первичный документ.
     * @return true - если акт является удаленным <br>
     *         иначе false
     */
    private boolean isActDeleted(TransshipmentAct transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .allMatch(TransshipmentActPosition::isDeleted);
    }

    public boolean isActDeleted(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .allMatch(TransshipmentActPositionDto::isDeleted);
    }

    public boolean hasLinkedDocuments(UUID id) {
        return hasLinkedDocuments(List.of(id));
    }

    private boolean hasLinkedDocuments(List<UUID> ids) {
        return transshipmentActsHasLinkedDocumentsQuery.perform(ids);
    }

    public boolean isExists(TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.isExists(searchCriteria);
    }

    public BigDecimal getAvailableSurplusVolume(@NonNull UUID inventoryPositionId,
                                                @NonNull List<UUID> excludedActPositionIds) {
        return availableSurplusVolumeFindQuery.perform(inventoryPositionId, excludedActPositionIds);
    }

    public Optional<TransshipmentAct> find(TransshipmentActSearchCriteria searchCriteria) {
        return transshipmentActs.find(searchCriteria);
    }

    public List<ActsDistributionInfo> getActsDistributionInfo(
            @NonNull ActsDistributionInfoSearchCriteria searchCriteria) {
        return actsDistributionInfoQuery.perform(searchCriteria);
    }

    /**
     * Метод связывает акты "на голове" трубы и "на хвосте".
     * @param  distributionInfo Информация по распределению объемов по актам
     */
    @Transactional
    public void linkPipeActs(List<ActsDistributionInfo> distributionInfo) {
        val allActIds = distributionInfo.stream()
                .flatMap(d -> d.getAllAvailableActIds().stream())
                .collect(Collectors.toSet());

        val searchCriteria = TransshipmentActSearchCriteria.builder()
                .ids(allActIds)
                .build();

        var acts = getActs(searchCriteria);

        Set<TransshipmentActDto> allTailActs = new HashSet<>();

        distributionInfo.forEach(d -> {
            // Получаем списки актов, характеризующие доступный к распределению
            // "на голове" и "хвосте" объемы
            var headActs = resolveActGroup(acts, d.getAvailableHead());
            var tailActs = resolveActGroup(acts, d.getAvailableTail());

            var headPositions = headActs.stream()
                    .flatMap(act -> act.getPositions().stream())
                    .filter(p -> !p.isDeleted())
                    .peek(position -> {
                        // Считаем предполагаемый объем позиции "на хвосте" по формуле:
                        // [Объем позиции] * (100 - [Расчетный коэффициент потерь]) / 100
                        BigDecimal expectedTailPositionVolume = position.getAmount().getValue()
                                .multiply((HUNDRED.subtract(d.getLossCoefficient())))
                                .divide(HUNDRED, 3, RoundingMode.HALF_UP);

                        // Записываем остаток к распределению позиции "на голове" как предполагаемый объем "хвоста"
                        // - сумма["Масса нетто, т" позиций из следующих актов с такой же отгрузкой]
                        position.setRemains(expectedTailPositionVolume.subtract(
                                headActPositionShippedVolumeCalculationQuery.perform(position.getId())));
                    })
                    .sorted(TransshipmentActPositionComparatorProvider.getHeadActPositionComparator())
                    .collect(toList());

            for (TransshipmentActDto tail : tailActs) {
                // Считаем остаток для связки акта на хвосте как ["Масса нетто по документу, т" акта на хвосте]
                // - [Сумма "Масса нетто, т" позиций акта на хвосте, содержащих непустое поле "Отгрузка"]
                BigDecimal tailActRemains = tail.getDocumentValue().subtract(
                        getActTotalVolume(tail, p -> p.getShipment() != null));

                // Если [Остаток для связки на хвосте] > сумма[Остаток к распределению позиции на голове] + 1
                // - переходим к следующему МП
                if (tailActRemains.compareTo(getPositionsTotalRemains(headPositions).add(BigDecimal.ONE)) > 0) {
                    break;
                }

                while (tailActRemains.compareTo(BigDecimal.ONE) >= 0
                        && getPositionsTotalRemains(headPositions).signum() > 0) {

                    for (TransshipmentActPositionDto headPosition : headPositions) {

                        // Если [Остаток позиции на голове] >= 1:
                        // пытаемся распределить его в позиции на хвосте
                        // Иначе:
                        // [Остаток позиции на голове] = 0
                        if (headPosition.getRemains().compareTo(BigDecimal.ONE) >= 0) {

                            // Для каждой позиции акта на голове с остатком к распределению > 1,
                            // проверяем, есть ли в акте на хвосте позиция с той же отгрузкой
                            // и актом на голове в поле "Номер документа предыдущего плеча"
                            var matchingPositionOpt = tail.getPositions()
                                    .stream()
                                    .filter(p -> Objects.equals(p.getShipment(), headPosition.getShipment())
                                            && Objects.equals(p.getPreviousTransshipmentAct(),
                                                headPosition.getTransshipmentAct()))
                                    .findFirst();

                            if (matchingPositionOpt.isPresent()) {
                                TransshipmentActPositionDto matchingPosition = matchingPositionOpt.get();

                                // Если остаток на хвосте больше остатка позиции на голове:
                                // Записываем в позицию объем = текущий объем + [Остаток позиции на голове]
                                // Иначе:
                                // Записываем в позицию объем = текущий объем + [Остаток на хвосте]
                                if (tailActRemains.compareTo(headPosition.getRemains()) > 0) {

                                    AmountDto newTailAmount = AmountDto.builder()
                                            .value(matchingPosition.getAmount().getValue()
                                                    .add(headPosition.getRemains()))
                                            .uom(matchingPosition.getAmount().getUom())
                                            .build();

                                    tail.getPositions()
                                            .stream()
                                            .filter(p -> p.equals(matchingPosition))
                                            .forEach(p -> p.setAmount(newTailAmount));

                                    // [Остаток на хвосте] = [Остаток на хвосте] - [Остаток позиции на голове]
                                    // [Остаток позиции на голове] = 0
                                    tailActRemains = tailActRemains.subtract(headPosition.getRemains());
                                    headPosition.setRemains(BigDecimal.ZERO);
                                } else {
                                    AmountDto newTailAmount = AmountDto.builder()
                                            .value(matchingPosition.getAmount().getValue().add(tailActRemains))
                                            .uom(matchingPosition.getAmount().getUom())
                                            .build();

                                    tail.getPositions()
                                            .stream()
                                            .filter(p -> p.equals(matchingPosition))
                                            .forEach(p -> p.setAmount(newTailAmount));

                                    // Если [Остаток позиции на голове] - [Остаток на хвосте] >= 1:
                                    // [Остаток поз. на голове] = [Остаток поз. на голове] - [Остаток на хвосте]
                                    // Иначе:
                                    // [Остаток позиции на голове] = 0
                                    if ((headPosition.getRemains().subtract(tailActRemains))
                                            .compareTo(BigDecimal.ONE) >= 0) {

                                        headPosition.setRemains(headPosition.getRemains().subtract(tailActRemains));
                                    } else {
                                        headPosition.setRemains(BigDecimal.ZERO);
                                    }

                                    // [Остаток на хвосте] = 0
                                    tailActRemains = BigDecimal.ZERO;
                                    break;
                                }
                            } else {
                                // Если не нашли позицию с той же отгрузкой и актом на голове - проверяем:
                                // Если [Остаток на хвосте] > [Остаток позиции на голове]:
                                // Добавляем позицию объемом равным [Остаток позиции на голове]
                                // Иначе:
                                // Добавляем позицию объемом равным [Остаток на хвосте]
                                if (tailActRemains.compareTo(headPosition.getRemains()) > 0) {
                                    tail.getPositions()
                                            .add(createTailPosition(headPosition, tail, headPosition.getRemains()));

                                    // [Остаток на хвосте] = [Остаток на хвосте] - [Остаток позиции на голове]
                                    // [Остаток позиции на голове] = 0
                                    tailActRemains = tailActRemains.subtract(headPosition.getRemains());
                                    headPosition.setRemains(BigDecimal.ZERO);
                                } else {
                                    tail.getPositions()
                                            .add(createTailPosition(headPosition, tail, tailActRemains));

                                    // Если [Остаток позиции на голове] - [Остаток на хвосте] >= 1:
                                    // [Остаток позиции на голове] = [Остаток позиции на голове] - [Остаток на хвосте]
                                    // Иначе:
                                    // [Остаток позиции на голове] = 0
                                    if ((headPosition.getRemains().subtract(tailActRemains))
                                            .compareTo(BigDecimal.ONE) >= 0) {

                                        headPosition.setRemains(headPosition.getRemains().subtract(tailActRemains));
                                    } else {
                                        headPosition.setRemains(BigDecimal.ZERO);
                                    }

                                    // [Остаток на хвосте] = 0
                                    tailActRemains = BigDecimal.ZERO;
                                    break;
                                }
                            }
                        } else {
                            headPosition.setRemains(BigDecimal.ZERO);
                        }

                        // Если [Остаток на хвосте] меньше 1:
                        // Выходим из рассмотрения позиций на голове
                        if (tailActRemains.compareTo(BigDecimal.ONE) < 0) {
                            break;
                        }
                    }
                }

                // Если 0 < [Остаток на хвосте] < 1:
                // В позицию акта на хвосте с отгрузкой
                // и max(Дата пред. плеча, Номер пред. плеча, Дата отгрузки, Номер отгрузки, Объем)
                // добавляем [Остаток на хвосте].
                if (tailActRemains.signum() > 0
                        && tailActRemains.compareTo(BigDecimal.ONE) < 0) {

                    var maxTailPositionOpt = tail.getPositions()
                            .stream()
                            .filter(p -> p.getShipment() != null)
                            .max(TransshipmentActPositionComparatorProvider.getTailActPositionComparator());

                    if (maxTailPositionOpt.isPresent()) {
                        var maxTailPosition = maxTailPositionOpt.get();

                        AmountDto amount = AmountDto.builder()
                                .uom(maxTailPosition.getAmount().getUom())
                                .value(maxTailPosition.getAmount().getValue().add(tailActRemains))
                                .build();

                        tail.getPositions()
                                .stream()
                                .filter(p -> p.equals(maxTailPosition))
                                .forEach(p -> p.setAmount(amount));
                    }
                }

                // Если есть хотя бы одна позиция без отгрузки на хвосте,
                // но при этом есть отгруженные позиции,
                // то удаляем все позиции без отгрузки из хвоста
                if (needToRemoveUnShippedPositions(tail)) {
                    tail.getPositions()
                            .removeIf(p -> p.getShipment() == null);
                }
            }
            allTailActs.addAll(tailActs);
        });

        allTailActs.stream()
                .peek(tailAct -> {
                    AmountDto amount = AmountDto.builder()
                            .value(getActTotalVolume(tailAct, p -> true))
                            .uom(tailAct.getAmount().getUom())
                            .build();

                    tailAct.setAmount(amount);
                })
                .map(mapper::mapToEntity)
                .forEach(this::save);
    }

    private List<TransshipmentActDto> resolveActGroup(List<TransshipmentActDto> acts,
                                                      List<AvailableDistribution> distribution) {
        return acts.stream()
                .filter(act -> distribution.stream()
                        .map(AvailableDistribution::getActId)
                        .anyMatch(id -> id.equals(act.getId())))
                .sorted(TransshipmentActComparatorProvider.getActDateNumberComparator())
                .collect(toList());
    }

    private BigDecimal getActTotalVolume(TransshipmentActDto act,
                                         Predicate<TransshipmentActPositionDto> positionPredicate) {
        return act.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .filter(positionPredicate)
                .map(TransshipmentActPositionDto::getAmount)
                .map(AmountDto::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal getPositionsTotalRemains(List<TransshipmentActPositionDto> positions) {
        return positions.stream()
                .filter(p -> !p.isDeleted())
                .map(TransshipmentActPositionDto::getRemains)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private TransshipmentActPositionDto createTailPosition(TransshipmentActPositionDto headPosition,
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

    private boolean needToRemoveUnShippedPositions(TransshipmentActDto transshipmentAct) {
        boolean hasShippedPositions = isAnyPositionMatchPredicate(transshipmentAct, p -> p.getShipment() != null);
        boolean hasUnShippedPositions = isAnyPositionMatchPredicate(transshipmentAct, p -> p.getShipment() == null);

        return hasShippedPositions && hasUnShippedPositions;
    }

    private boolean isAnyPositionMatchPredicate(TransshipmentActDto transshipmentAct,
                                                Predicate<TransshipmentActPositionDto> predicate) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .anyMatch(predicate);
    }

    public Map<PlanBatchDto, List<TransshipmentActPositionDto>> getPositionsGroupedByPlanBatch(
            UUID actTypeId,
            UUID operationPointId,
            List<PlanBatchDto> planBatches,
            List<UUID> positionsIdsToExclude) {

        List<Integer> planBatchesIds = planBatches.stream()
                .map(PlanBatchDto::getId)
                .collect(toList());

        return transshipmentActs.getPositionsBy(actTypeId, operationPointId, planBatchesIds, positionsIdsToExclude)
                .stream()
                .map(positionMapper::mapToDto)
                .collect(Collectors.groupingBy(TransshipmentActPositionDto::getPlanBatch, toList()));
    }

    public TransshipmentActPositionDto buildPositionBySurplus(InventorySurplusBalanceDto inventoryPositionBalance,
                                                              String inventoryStubActNumberFormat) {
        var surplusData = inventoryPositionBalance.getSurplusData();

        var inventorySurplus = inventoryService.get(surplusData.getInventoryId());
        var inventoryPositionSurplus = inventorySurplus.getPositions()
                .stream()
                .filter(pos -> Objects.equals(surplusData.getInventoryPositionId(), pos.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty inventory position"));

        // Приравниваем излишек инвентаризации к акту приема для корректной сортировки строк в FIFO-таблице
        TransshipmentActDto stubSurplusAct = TransshipmentActDto.builder()
                .number(String.format(inventoryStubActNumberFormat, inventorySurplus.getNumber(),
                        inventoryPositionSurplus.getNumber()))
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
                        .uom(uoms.getByCode(KsssCodeConstants.Uom.TON))
                        .value(inventoryPositionBalance.getBalance())
                        .build())
                .build();
    }

    public Collection<TransshipmentActDto> getTransshipmentActsWithNoShipmentAndSurplus(Collection<UUID> ids) {
        return transshipmentActs.getTransshipmentActsWithNoShipmentAndSurplus(ids);
    }

    public Collection<TransshipmentActDto> getActsWithDeletedShipments(@NonNull Collection<UUID> ids) {
        return transshipmentActs.getActsWithDeletedShipments(ids);
    }

    public List<ExternalLinkedDocumentDataDto> getExternalLinkedDocumentsData(@NonNull UUID documentId) {
        return externalLinkedDocumentsDataQuery.perform(documentId);
    }

    public List<LinkedCustomCargoDeclarationDto> getLinkedCustomCargoDeclarations(@NonNull UUID documentId) {
        return linkedCustomCargoDeclarationQuery.perform(documentId);
    }
}
