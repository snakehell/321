package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointService;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.TankerloadsForAddingToPlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.NotifyPartyDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.RelatedShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadActualLoadingDataDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedForm;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstruction;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadIntegrationRequestStatus;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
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
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT_WITHOUT_DOTS;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TankerloadService {
    TransshipmentActService transshipmentActService;
    TankerloadsReportQuery reportQuery;
    TankerloadActualLoadingDataQuery actualLoadingDataQuery;
    Tankerloads tankerloads;
    LoadingInstructions loadingInstructions;
    CargoAcceptanceTypes cargoAcceptanceTypes;
    NotifyParties notifyParties;
    LoadingInstructionDocumentTypes loadingInstructionDocumentTypes;
    TankerloadPositions tankerloadPositions;
    PlanBatchesForAddingToTankerloadPositionsQuery planBatchesForAddingToTankerloadPositionsQuery;
    TankerloadsForAddingToPlanBatchQuery tankerloadsForAddingToPlanBatchQuery;
    RequestedEntitiesFindQuery<Tankerload> requestedEntitiesFindQuery;
    TankerloadMapper tankerloadMapper;
    CargoAcceptanceTypeMapper cargoAcceptanceTypeMapper;
    NotifyPartyMapper notifyPartyMapper;
    LoadingInstructionDocumentTypeMapper loadingInstructionDocumentTypeMapper;
    PlanBatchMapper planBatchMapper;
    TankerloadPositionMapper tankerloadPositionMapper;
    LoadingInstructionMapper loadingInstructionMapper;
    UnloadPointService unloadPointService;
    TankerloadPrintedFormQuery printedFormQuery;
    IntegrationRequestService integrationRequestService;

    public List<TankerloadReportDto> getReport(@NonNull SearchCriteria searchCriteria) {
        return reportQuery.perform(searchCriteria);
    }

    public TankerloadDto get(@NonNull UUID id) {
        return tankerloadMapper.mapToDto(tankerloads.get(id));
    }

    public Optional<TankerloadActualLoadingDataDto> getActualLoadingData(@NonNull UUID id) {
        return actualLoadingDataQuery.getActualLoadingData(id);
    }

    public List<CargoAcceptanceTypeDto> getAllCargoAcceptanceTypes() {
        return cargoAcceptanceTypes.getAll()
                .stream()
                .map(cargoAcceptanceTypeMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<NotifyPartyDto> getAllNotifyParties() {
        return notifyParties.getAll()
                .stream()
                .map(notifyPartyMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public TankerloadDto save(TankerloadDto tankerload,
                              List<RelatedShipmentDto> relatedShipmentsToSave,
                              String userCompanyId) {
        processLoadingInstructions(tankerload);
        processTankerloadPositions(tankerload, relatedShipmentsToSave);

        saveUnloadPoints(tankerload.getLoadingInstructions());
        TankerloadDto savedTankerload = tankerloadMapper.mapToDto(saveTankerload(tankerload));
        saveOutsideActs(relatedShipmentsToSave, userCompanyId);

        exportTankerloads(List.of(savedTankerload.getId()));

        return savedTankerload;
    }

    @Transactional
    public RequestResult<Tankerload> markDeleted(@NonNull UUID id) {
        Tankerload tankerload = tankerloads.get(id);

        if (tankerload.isDeleted()) {
            return RequestResult.buildFailureRequestResult("selectedRecordHasAlreadyBeenDeleted");
        }

        if (hasLinkedDocuments(tankerload)) {
            return RequestResult.buildFailureRequestResult("unableToDeleteRecordThereAreRelatedDocuments");
        }

        tankerload.setDeleted(true);

        Tankerload savedTankerload = tankerloads.add(tankerload);

        exportTankerloads(List.of(tankerload.getId()));

        return RequestResult.buildSuccessRequestResult(savedTankerload);
    }

    @Transactional
    public void exportTankerloads(@NotNull Collection<UUID> tankerloadIds) {
        try {
            val entities = tankerloadIds.stream()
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
            integrationRequestService.post(DataFlow.TANKERLOADS,
                    entities,
                    TankerloadIntegrationRequestStatus::new);
        } catch (Exception e) {
            log.error("Failed to post integration request of tankerloads with ids = " + tankerloadIds, e);
        }
    }

    private boolean hasLinkedDocuments(Tankerload tankerload) {
        return !CollectionUtils.isEmpty(tankerload.getTankerloadPositions())
                || !CollectionUtils.isEmpty(tankerload.getLoadingInstructions());
    }

    private void processLoadingInstructions(TankerloadDto tankerload) {
        int emptyInstructionCounter = 0;
        List<LoadingInstructionDto> instructionsWithNullNumber = tankerload.getLoadingInstructions()
                .stream()
                .filter(i -> i.getNumber() == null)
                .collect(Collectors.toList());

        for (LoadingInstructionDto instruction : instructionsWithNullNumber) {
            emptyInstructionCounter++;
            instruction.setNumber(generateInstructionNumber(instruction.getCreationDate(),
                    emptyInstructionCounter));
        }
    }

    private String generateInstructionNumber(LocalDate creationDate, Integer ordinalNumber) {
        Integer nextNumber = ordinalNumber + loadingInstructions.getMaxOrdinalNumberFor(creationDate);
        return DateUtils.getDateFormatter(DEFAULT_WITHOUT_DOTS).format(creationDate)
                + "/" + String.format("%02d", nextNumber);
    }

    /**
     * Метод сохраняет все пункты разгрузки, которые введены вручную.<br>
     * - Если пункт разгрузки с таким же destination уже сохранен в БД, то ему проставляется id из БД. <br>
     * - Если пункт разгрузка с таким destination еще нет, сохраняем его в БД.
     * @param loadingInstructions Список погрузочных инструкций танкерной номинации
     */
    private void saveUnloadPoints(List<LoadingInstructionDto> loadingInstructions) {
        loadingInstructions.stream()
                .flatMap(li -> li.getUnloadPoints().stream())
                .forEach(liup -> liup.setUnloadPoint(unloadPointService.ensure(liup.getUnloadPoint())));
    }

    private void processTankerloadPositions(TankerloadDto tankerload, List<RelatedShipmentDto> relatedShipmentsToSave) {
        TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                .tankerloadId(tankerload.getId())
                .build();
        List<TankerloadPositionDto> savedPositions = tankerload.getId() != null
                ? getAllTankerloadPositions(searchCriteria)
                : new ArrayList<>();
        List<TankerloadPositionDto> positionsToSave = relatedShipmentsToSave.stream()
                .map(RelatedShipmentDto::getTankerloadPosition)
                .collect(Collectors.toList());

        savedPositions.forEach(sp -> {
            if (!positionsToSave.contains(sp) && sp.getPlanBatch() == null) {
                tankerload.getTankerloadPositions().remove(sp);
            }
        });

        tankerload.getTankerloadPositions()
                .stream()
                .filter(p -> !tankerload.getLoadingInstructions().contains(p.getLoadingInstruction()))
                .forEach(p -> p.setLoadingInstruction(null));
    }

    private Tankerload saveTankerload(TankerloadDto tankerload) {
        return tankerloads.add(tankerloadMapper.mapToEntity(tankerload));
    }

    private void saveOutsideActs(List<RelatedShipmentDto> relatedShipmentsToSave, String userCompanyId) {
        relatedShipmentsToSave.stream()
                .filter(RelatedShipmentDto::isOnlyOneOutsideAct)
                .map(RelatedShipmentDto::getTransshipmentAct)
                .filter(act -> !CollectionUtils.isEmpty(act.getPositions()))
                .forEach(act -> transshipmentActService.save(act, userCompanyId));
    }

    public List<PlanBatchDto> getAllAvailableForAddingPlanBatches(LoadingInstructionDto loadingInstruction) {
        return planBatchesForAddingToTankerloadPositionsQuery.perform(loadingInstruction)
                .stream()
                .map(planBatchMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<TankerloadPositionDto> getAllTankerloadPositions(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria) {
        return tankerloadPositions.getAll(searchCriteria)
                .stream()
                .map(tankerloadPositionMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public Optional<TankerloadPositionDto> getSuitableTankerloadPosition(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria) {
        return tankerloadPositions.getSuitableTankerloadPosition(searchCriteria)
                .map(tankerloadPositionMapper::mapToDto);
    }

    public Optional<TankerloadPosition> findTankerloadPosition(@NonNull TransshipmentAct transshipmentAct) {
        return tankerloadPositions.findTankerloadPosition(transshipmentAct);
    }

    public List<TankerloadDto> getAvailableTankerloads(
            @NonNull TankerloadsForAddingToPlanBatchSearchCriteria searchCriteria) {
        return tankerloadsForAddingToPlanBatchQuery.perform(searchCriteria)
                .stream()
                .map(tankerloadMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public TankerloadDto getTankerloadFromInitialPosition(@NonNull Integer planBatchId) {
        TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                .planBatchId(planBatchId)
                .initial(true)
                .build();
        return getAllTankerloadPositions(searchCriteria)
                .stream()
                .map(TankerloadPositionDto::getTankerload)
                .findFirst()
                .orElse(null);
    }

    public LoadingInstructionDto getLoadingInstruction(@NonNull UUID id) {
        LoadingInstruction loadingInstruction = loadingInstructions.get(id);
        LoadingInstructionDto loadingInstructionDto = loadingInstructionMapper.mapToDto(loadingInstruction);
        loadingInstructionDto.setTankerload(tankerloadMapper.mapToDto(loadingInstruction.getTankerload()));
        return loadingInstructionDto;
    }

    public List<TankerloadPrintedForm> getPrintedForms(@NotNull SearchCriteria searchCriteria) {
        return printedFormQuery.perform(searchCriteria);
    }

    public Collection<Tankerload> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }
}
