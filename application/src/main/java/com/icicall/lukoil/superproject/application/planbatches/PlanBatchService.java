package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.application.Entities;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestHistoryQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentIntegrationService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocuments;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionMapper;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositions;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.utils.RequestStatus.RequestStatusBuilder;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchExportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchIntegrationRequestSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPrintedForm;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSoldInfo;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchCode;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatchIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.application.utils.Constants.INTEGRATION_DELAY_STEP;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PlanBatchService {
    PlanBatches planBatches;
    TankerloadPositions tankerloadPositions;
    ShippingDocuments shippingDocuments;
    Entities entities;
    PlanBatchMapper mapper;
    TankerloadPositionMapper tankerloadPositionMapper;
    PlanBatchesReportQuery planBatchesReportQuery;
    PlanBatchPrintedFormQuery printedFormQuery;
    PlanBatchCustomizablePrintedFormQuery customizablePrintedFormQuery;
    IntegrationRequestHistoryQuery<PlanBatch> integrationRequestHistoryQuery;
    IntegrationResponseProcessableCheckQuery<PlanBatch> integrationResponseProcessableCheckQuery;
    IntegrationRequestService integrationRequestService;
    TankerloadService tankerloadService;
    ShippingDocumentIntegrationService shippingDocumentIntegrationService;
    RequestedEntitiesFindQuery<PlanBatch> requestedEntitiesFindQuery;
    PlanBatchIntegrationChangesTracker planBatchIntegrationChangesTracker;
    PlanBatchesSoldInfoQuery planBatchesSoldInfoQuery;
    PlanBatchHasLinkedDocumentsQuery planBatchHasLinkedDocumentsQuery;
    PlanBatchHasRequestStatusesQuery planBatchHasRequestStatusesQuery;
    PlanBatchHasLinkedActPositionsWithRequestStatusesQuery postedTransshipmentPositionsQuery;
    PlanBatchRelatedParentFindQuery planBatchRelatedParentFindQuery;
    PlanBatchesForExportFindQuery planBatchesForExportFindQuery;
    PlanBatchShippedGostVolumesQuery planBatchShippedGostVolumesQuery;

    public List<PlanBatchDto> getAll(@NonNull PlanBatchSearchCriteria searchCriteria) {
        return planBatches.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<PlanBatchReportDto> getReports(@NonNull PlanBatchSearchCriteria searchCriteria) {
        return planBatchesReportQuery.perform(searchCriteria);
    }

    public PlanBatchSoldInfo getSoldInfo(@NonNull PlanBatchSearchCriteria searchCriteria) {
        return planBatchesSoldInfoQuery.getSoldInfo(searchCriteria);
    }

    public PlanBatchDto get(@NonNull Integer id) {
        return mapper.mapToDto(planBatches.get(id));
    }

    public Optional<PlanBatch> find(@NonNull Integer id) {
        return Optional.ofNullable(planBatches.get(id));
    }

    @Transactional
    public PlanBatch save(PlanBatch planBatch) {
        return planBatches.add(planBatch);
    }

    @Transactional
    public RequestResult<PlanBatchDto> save(PlanBatchDto planBatchDto, List<TankerloadPositionDto> positions) {
        List<UUID> deletedPositionIds = positions.stream()
                .filter(TankerloadPositionDto::isDeleted)
                .map(TankerloadPositionDto::getId)
                .collect(Collectors.toList());

        if (tankerloadService.hasLinkedTransshipmentActPositions(deletedPositionIds)) {
            return RequestResult.buildFailureRequestResult(
                    planBatchDto, "unableToDeleteRecordThereAreRelatedDocuments");
        }

        PlanBatch previous = planBatchDto.getId() == null
                ? null
                : planBatches.get(planBatchDto.getId());

        if (planBatchDto.getReadinessStatus() != ReadinessStatus.DRAFT) {
            boolean needToUpIntegrationVersion = planBatchIntegrationChangesTracker.isModified(
                    planBatchIntegrationChangesTracker.get(planBatchDto),
                    planBatchIntegrationChangesTracker.get(previous));
            if (needToUpIntegrationVersion) {
                planBatchDto.setIntegrationVersion(Instant.now());
            }
        }

        PlanBatch planBatch = mapper.mapToEntity(planBatchDto);
        ShippingDocument currentShippingDocument = planBatch.getShippingDocument();

        planBatch.setShippingDocument(null);
        PlanBatch savedPlanBatch = planBatches.add(planBatch);

        saveShippingDocument(savedPlanBatch, currentShippingDocument, planBatchDto.getShippingDocument());
        processTankerloadPositions(savedPlanBatch, positions);

        return RequestResult.buildSuccessRequestResult(mapper.mapToDto(savedPlanBatch));
    }

    private void saveShippingDocument(PlanBatch planBatch,
                                      ShippingDocument currentShippingDocument,
                                      ShippingDocumentDto changedShippingDocumentDto) {
        ShippingDocument shippingDocument = null;

        if (!planBatch.getBusinessOperation().isTransportable()) {
            if (changedShippingDocumentDto != null) {
                ShippingDocument saved = currentShippingDocument == null
                        ? new ShippingDocument(planBatch)
                        : currentShippingDocument;

                saved.setRouteTelegramNumber(changedShippingDocumentDto.getRouteTelegramNumber());
                saved.setRouteTelegramDate(changedShippingDocumentDto.getRouteTelegramDate());

                shippingDocument = shippingDocuments.add(saved);
            } else if (currentShippingDocument != null) {
                shippingDocuments.remove(currentShippingDocument);
            }
        } else {
            shippingDocument = currentShippingDocument;
        }

        planBatch.setShippingDocument(shippingDocument);
    }

    private void processTankerloadPositions(PlanBatch savedPlanBatch, List<TankerloadPositionDto> positions) {
        autoBindTankerloadPositions(savedPlanBatch, positions);
        Set<UUID> tankerloadIds = new HashSet<>();

        positions.stream()
                .map(tankerloadPositionMapper::mapToEntity)
                .forEach(p -> {
                    p.setPlanBatch(savedPlanBatch);
                    tankerloadIds.add(p.getTankerload().getId());
                    tankerloadPositions.add(p);
                });

        tankerloadService.exportTankerloads(tankerloadIds);
    }

    private void autoBindTankerloadPositions(PlanBatch planBatch, List<TankerloadPositionDto> positions) {
        if (planBatch.getCargoType() != CargoType.OIL_PRODUCT) {
            return;
        }

        List<TankerloadPositionDto> newPositions = positions.stream()
                .filter(TankerloadPositionDto::isCopyOrNew)
                .toList();

        if (newPositions.isEmpty()) {
            return;
        }

        Set<UUID> tankerloadIds = newPositions.stream()
                .map(p -> p.getTankerload().getId())
                .collect(Collectors.toSet());

        TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                .materialId(planBatch.getMaterial().getId())
                .tankerloadIds(tankerloadIds)
                .build();

        Map<UUID, List<TankerloadPositionDto>> availablePositionsMap =
                tankerloadPositions.findSuitableTankerloadPositionIdsForAutoBinding(searchCriteria);

        newPositions.forEach(p -> {
            List<TankerloadPositionDto> availableTankerloadPositions =
                    availablePositionsMap.get(p.getTankerload().getId());

            if (!CollectionUtils.isEmpty(availableTankerloadPositions)) {
                TankerloadPositionDto tankerloadPosition =
                        availableTankerloadPositions.remove(availableTankerloadPositions.size() - 1);

                p.setId(tankerloadPosition.getId());
                p.setSalesContract(tankerloadPosition.getSalesContract());
            }
        });
    }

    @Transactional
    public RequestResult<PlanBatch> markDeleted(@NonNull Integer id) {
        PlanBatch planBatch = planBatches.get(id);
        final ShippingDocument shippingDocument = planBatch.getShippingDocument();

        if (planBatch.isDeleted()) {
            return RequestResult.buildFailureRequestResult("selectedRecordHasAlreadyBeenDeleted");
        }

        if (planBatchHasLinkedDocumentsQuery.perform(id)) {
            return RequestResult.buildFailureRequestResult("unableToDeletePlanBatchThereAreRelatedDocuments");
        }

        planBatch.setDeleted(true);

        Set<UUID> tankerloadIds = new HashSet<>();
        getLinkedTankerloadPositionsToPlanBatch(planBatch.getId())
                .forEach(lp -> {
                    if (!lp.isDeleted()) {
                        tankerloadIds.add(lp.getTankerload().getId());
                        lp.setDeleted(true);
                        lp.setBalance(false);
                        lp.setInitial(false);
                    }
                });

        tankerloadService.exportTankerloads(tankerloadIds);

        if (planBatch.getReadinessStatus() != com.icicall.lukoil.superproject.domain.main.enums.ReadinessStatus.DRAFT) {
            planBatch.setIntegrationVersion(Instant.now());
        }

        save(planBatch);

        if (shippingDocument != null) {
            processDeletionShippingDocument(shippingDocument);
        }

        exportTuple(planBatch, shippingDocument);

        return RequestResult.buildSuccessRequestResult(planBatch);
    }

    private List<TankerloadPosition> getLinkedTankerloadPositionsToPlanBatch(Integer planBatchId) {
        TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                .planBatchId(planBatchId)
                .build();
        return tankerloadPositions.getAll(searchCriteria);
    }

    public boolean hasPostedRequestStatuses(Integer id) {
        return planBatchHasRequestStatusesQuery.perform(buildPlanBatchPostStatusSearchCriteria(id));
    }

    public boolean hasLinkedActPositionsWithPostStatus(Integer id) {
        return postedTransshipmentPositionsQuery.perform(buildPlanBatchPostStatusSearchCriteria(id));
    }

    private PlanBatchIntegrationRequestSearchCriteria buildPlanBatchPostStatusSearchCriteria(Integer id) {
        return PlanBatchIntegrationRequestSearchCriteria.builder()
                .planBatchId(id)
                .requestStatuses(List.of(RequestStatus.POSTED))
                .build();
    }

    private void processDeletionShippingDocument(ShippingDocument shippingDocument) {
        shippingDocument.setDeleted(true);
        shippingDocuments.add(shippingDocument);
    }

    //TODO: refactor delay
    /**
     * Метод позволяет отправить плановую партию и соответствующие документы транспортного заказа.
     * Интервал обработки запросов на интеграцию 3 минуты.
     */
    private void exportTuple(@NotNull PlanBatch planBatch, ShippingDocument shippingDocument) {
        List<Consumer<Duration>> delayedExporters = new ArrayList<>();

        if (shippingDocument != null && planBatch.getBusinessOperation().isTransportable()) {
            UUID shippingDocumentId = shippingDocument.getId();

            val postedRouteTelegram = shippingDocumentIntegrationService.hasPostedRequestStatus(
                    shippingDocumentId, DataFlow.ROUTE_TELEGRAMS);
            if (postedRouteTelegram) {
                delayedExporters.add(
                        delay -> shippingDocumentIntegrationService.exportRouteTelegram(shippingDocumentId, delay));
            }

            val postedPaymentAssignment = shippingDocumentIntegrationService.hasPostedRequestStatus(
                    shippingDocumentId, DataFlow.PAYMENT_ASSIGNMENTS);
            if (postedPaymentAssignment) {
                delayedExporters.add(
                        delay -> shippingDocumentIntegrationService.exportPaymentAssignment(shippingDocumentId, delay));
            }
        }

        if (hasPostedRequestStatuses(planBatch.getId())) {
            delayedExporters.add(delay -> exportPlanBatch(planBatch, delay));
        }

        Duration delay = Duration.ZERO;
        Duration step = Duration.ofMinutes(INTEGRATION_DELAY_STEP);

        for (Consumer<Duration> delayedExporter : delayedExporters) {
            delayedExporter.accept(delay);
            delay = delay.plus(step);
        }
    }

    private void exportPlanBatch(@NotNull PlanBatch planBatch, Duration delay) {
        integrationRequestService.post(DataFlow.PLAN_BATCHES,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return String.valueOf(planBatch.getId());
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return planBatch.getIntegrationVersion();
                    }
                },
                PlanBatchIntegrationRequestStatus::new,
                delay);
    }

    public Collection<PlanBatch> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    @Transactional
    public void updateExternalCode(Integer id, String externalCode) {
        //TODO: check message order
        PlanBatch planBatch = planBatches.get(id);
        if (planBatch != null) {
            planBatch.setExternalCode(externalCode);
            planBatches.add(planBatch);
        }
    }

    @Transactional
    public void updatePlanBatchLinksExternalCode(Integer id, String externalCode) {
        PlanBatch planBatch = planBatches.get(id);

        PlanBatchCode planBatchCode = planBatch.getCodes()
                .stream()
                .filter(c -> c.getCodeType() == PlanBatchCode.EntityCodeType.PLAN_BATCH_LINK_EXTERNAL)
                .findFirst()
                .orElseGet(() -> {
                    PlanBatchCode code = new PlanBatchCode();
                    code.setPlanBatch(planBatch);
                    code.setCodeType(PlanBatchCode.EntityCodeType.PLAN_BATCH_LINK_EXTERNAL);
                    return code;
                });

        planBatchCode.setValue(externalCode);
        entities.save(planBatchCode);
    }

    public List<PlanBatchPrintedForm> getPlanBatchPrintedFormReport(@NonNull PlanBatchSearchCriteria searchCriteria) {
        return printedFormQuery.perform(searchCriteria)
                .stream()
                .sorted(Comparator.comparing(PlanBatchPrintedForm::getId, nullsLast(reverseOrder())))
                .collect(Collectors.toList());
    }

    public List<PlanBatchPrintedForm> getPlanBatchCustomizablePrintedFormReport(
            @NonNull PlanBatchSearchCriteria searchCriteria) {

        return customizablePrintedFormQuery.perform(searchCriteria)
                .stream()
                .sorted(Comparator.comparing(PlanBatchPrintedForm::getId, nullsLast(reverseOrder())))
                .collect(Collectors.toList());
    }

    public Collection<RequestHistory> getPlanBatchRequestHistory(int id) {
        return integrationRequestHistoryQuery.perform(String.valueOf(id), DataFlow.PLAN_BATCHES);
    }

    @Transactional
    public void exportPlanBatchLinks(@NotNull Integer planBatchId) {
        integrationRequestService.post(DataFlow.PLAN_BATCHES_LINKS,
                get(planBatchId),
                PlanBatchIntegrationRequestStatus::new);
    }

    public List<PlanBatchExportDto> getExportDetails(@NotEmpty List<Integer> ids,
                                                     List<TransferStatus> transferStatuses) {
        return planBatchesForExportFindQuery.perform(ids, transferStatuses);
    }

    @Transactional
    public com.icicall.lukoil.superproject.common.utils.RequestStatus exportPlanBatches(
            @NotNull List<Integer> planBatchIds) {
        Map<ExportValidationGroup, List<PlanBatchExportDto>> exportValidationGroups =
                splitOnValidationGroups(getExportDetails(planBatchIds, Collections.emptyList()));

        RequestStatusBuilder requestStatusBuilder =
                com.icicall.lukoil.superproject.common.utils.RequestStatus.builder();

        exportValidationGroups.entrySet()
                .stream()
                .filter(e -> e.getKey() != ExportValidationGroup.READY_TO_SEND)
                .forEach(e -> {
                    ExportValidationGroup validationGroup = e.getKey();
                    requestStatusBuilder.withMessage(validationGroup.getBundleKey(e.getValue()),
                            validationGroup.getParams(e.getValue()));
                });

        Collection<PlanBatchExportDto> readyToSend = exportValidationGroups.get(ExportValidationGroup.READY_TO_SEND);

        if (!CollectionUtils.isEmpty(readyToSend)) {
            integrationRequestService.post(DataFlow.PLAN_BATCHES, readyToSend, PlanBatchIntegrationRequestStatus::new);
        }

        return requestStatusBuilder.success()
                .build();
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public List<PlanBatchDto> getParents(@NotNull Integer id) {
        return planBatchRelatedParentFindQuery.perform(id)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public Map<Integer, BigDecimal> getShippedGostVolume(@NonNull Collection<Integer> planBatchIds) {
        return planBatchShippedGostVolumesQuery.perform(planBatchIds);
    }

    private Map<ExportValidationGroup, List<PlanBatchExportDto>> splitOnValidationGroups(
            Collection<PlanBatchExportDto> exportDtos) {
        return exportDtos.stream()
                .collect(Collectors.groupingBy(ExportValidationGroup::resolve, Collectors.toList()));
    }

    private enum ExportValidationGroup {
        DRAFTS() {
            @Override
            String getBundleKey(Collection<PlanBatchExportDto> exportDtos) {
                return exportDtos.size() == 1
                        ? "planBatchInDraftStatus"
                        : "planBatchesInDraftStatus";
            }
        },
        AWAITING_PROCESSING_STATUS() {
            @Override
            String getBundleKey(Collection<PlanBatchExportDto> exportDtos) {
                return exportDtos.size() == 1
                        ? "planBatchHasAlreadyBeenExported"
                        : "planBatchesHaveAlreadyBeenExported";
            }
        },
        READY_TO_SEND() {
            @Override
            String getBundleKey(Collection<PlanBatchExportDto> exportDtos) {
                return null;
            }
        };

        private static ExportValidationGroup resolve(PlanBatchExportDto exportDto) {
            if (exportDto.getReadinessStatus() == ReadinessStatus.DRAFT) {
                return DRAFTS;
            }

            if (!TransferStatus.getExportableTransferStatuses().contains(exportDto.getTransferStatus())) {
                return AWAITING_PROCESSING_STATUS;
            }

            return READY_TO_SEND;
        }

        abstract String getBundleKey(Collection<PlanBatchExportDto> exportDtos);

        List<String> getParams(Collection<PlanBatchExportDto> exportDtos) {
            String ids = exportDtos.stream()
                    .map(PlanBatchExportDto::getEntityId)
                    .collect(Collectors.joining(", "));
            return List.of(ids);
        }
    }
}
