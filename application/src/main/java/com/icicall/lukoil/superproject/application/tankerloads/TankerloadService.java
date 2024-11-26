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
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.TankerloadsForAddingToPlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.NotifyPartyDto;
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
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT_WITHOUT_DOTS;
import static java.util.stream.Collectors.minBy;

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
    NotifyParties notifyParties;
    TankerloadPositions tankerloadPositions;
    PlanBatchesForAddingToTankerloadPositionsQuery planBatchesForAddingToTankerloadPositionsQuery;
    TankerloadsForAddingToPlanBatchQuery tankerloadsForAddingToPlanBatchQuery;
    RequestedEntitiesFindQuery<Tankerload> requestedEntitiesFindQuery;
    PlanBatchesWithoutInitialTankerloadPositionsQuery planBatchesWithoutInitialTankerloadPositionsQuery;
    TankerloadMapper tankerloadMapper;
    NotifyPartyMapper notifyPartyMapper;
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

    public List<NotifyPartyDto> getAllNotifyParties() {
        return notifyParties.getAll()
                .stream()
                .map(notifyPartyMapper::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Метод сохранения танкерной номинации. <br>
     * @param  tankerload Номинация к сохранению
     * @param  actsToSave Список сторонних актов к сохранению
     * @return Сохраненная номинация.
     */
    @Transactional
    public TankerloadDto save(TankerloadDto tankerload,
                              List<TransshipmentActDto> actsToSave,
                              String userCompanyId) {
        processLoadingInstructions(tankerload);
        recalculateInitialSign(tankerload);

        saveUnloadPoints(tankerload.getLoadingInstructions());
        TankerloadDto savedTankerload = tankerloadMapper.mapToDto(saveTankerload(tankerload));
        actsToSave.forEach(a -> transshipmentActService.save(a, userCompanyId));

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
            tankerloadIds.stream()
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
                    )
                    .forEach(entity -> integrationRequestService.post(DataFlow.TANKERLOADS,
                            entity,
                            TankerloadIntegrationRequestStatus::new));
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

    private void recalculateInitialSign(TankerloadDto tankerload) {
        List<TankerloadPositionDto> linkedToPlanBatchPositions = tankerload.getTankerloadPositions()
                .stream()
                .filter(p -> p.getPlanBatch() != null)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(linkedToPlanBatchPositions)) {
            return;
        }

        setInitialIfNecessary(linkedToPlanBatchPositions);
        //TODO: add initial sign recalculation for mark deleted positions
    }

    /**
     * Проставление initial-признака позициям номинации, в случае если они связаны с ПП без initial-позиций.
     * В случае создания нескольких позиций с одной и той же ПП, признак initial проставляется той,
     * у которой предварительный номер коносамента меньше.
     */
    private void setInitialIfNecessary(List<TankerloadPositionDto> linkedToPlanBatchPositions) {
        var planBatchIds = linkedToPlanBatchPositions.stream()
                .map(TankerloadPositionDto::getPlanBatch)
                .map(PlanBatchDto::getId)
                .collect(Collectors.toSet());

        var planBatchesWithoutInitial = getPlanBatchesWithoutInitialTankerloadPositions(planBatchIds);

        linkedToPlanBatchPositions.stream()
                .filter(p -> planBatchesWithoutInitial.contains(p.getPlanBatch().getId()))
                .collect(Collectors.groupingBy(TankerloadPositionDto::getPlanBatch,
                        minBy(Comparator.comparing(TankerloadPositionDto::getBillOfLadingPlanNumber))))
                .forEach((planBatch, position) -> position.ifPresent(p -> p.setInitial(true)));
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

    private Tankerload saveTankerload(TankerloadDto tankerload) {
        return tankerloads.add(tankerloadMapper.mapToEntity(tankerload));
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

    //TODO: refactor
    public Optional<TankerloadPositionDto> findTankerloadPosition(@NonNull TransshipmentActDto transshipmentAct) {
        return tankerloadPositions.findTankerloadPosition(transshipmentAct)
                .map(tankerloadPositionMapper::mapToDto);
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

    public Optional<Tankerload> getRequestedEntity(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId)
                .stream()
                .findFirst();
    }

    private Collection<Integer> getPlanBatchesWithoutInitialTankerloadPositions(
            @NonNull Collection<Integer> planBatchIds) {

        return planBatchesWithoutInitialTankerloadPositionsQuery.perform(planBatchIds);
    }
}
