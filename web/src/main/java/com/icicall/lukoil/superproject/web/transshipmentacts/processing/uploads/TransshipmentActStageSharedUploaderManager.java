package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActDataProvider;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.transshipmentacts.TransshipmentActUploadService;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageDto;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageDto.UploadDocumentStageDtoBuilder;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.ProcessedAct;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.ProcessedActPosition;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.ProcessingResult;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.upload.files.importer.ParserUploadConfigurationService;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentParser;
import com.icicall.lukoil.superproject.web.cargomovement.TransshipmentActPositionCopyStrategy;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Servlets;
import org.primefaces.model.file.UploadedFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TRANSSHIPMENT_ACT_UPLOADS;
import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.PROCESSING;
import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.SAVING;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isNumeric;
import static com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig.importQuietly;
import static com.icicall.lukoil.superproject.web.utils.Constants.MAX_FILE_SIZE_IN_BYTES;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public class TransshipmentActStageSharedUploaderManager implements Serializable {
    final UploadDocumentParser uploadDocumentParser;
    final TransshipmentActUploadDtoConverter uploadDtoConverter;
    final TransshipmentActPositionsMerging transshipmentActPositionsMerging;
    final TransshipmentActPositionsFifoMerging transshipmentActPositionsFifoMerging;
    final TransshipmentActService transshipmentActService;
    final TransshipmentActDataProvider actDataProvider;
    final CargoMovementService cargoMovementService;
    final FifoActUploadedFilters filters;
    final UploadDocumentEventService uploadDocumentEventService;
    final TransshipmentActUploadService transshipmentActUploadService;
    final User currentUser;
    final List<UploadConfigurationDto<TransshipmentActUploadDto>> uploadConfigurations;
    final TransshipmentActPositionSavedMapper transshipmentActPositionSavedMapper;
    final TransshipmentActsFileUploadEventProcessor fileUploadEventProcessor;
    final InventoryService inventoryService;
    final TransshipmentActPositionCopyStrategy transshipmentActPositionCopyStrategy;

    Mode mode = Mode.UPLOAD;
    UploadDocumentEventDto event;
    byte[] content;
    TransshipmentActsDataHolder receiptActs;
    TransshipmentActsDataHolder dispatchActs;
    Collection<TransshipmentActUploadDto> dtos;
    Collection<ConvertedData> actData;
    boolean savingAvailable = false;

    @Getter
    @Setter
    UploadedFile file;

    @Getter
    boolean fileUploaded = false;
    @Getter
    boolean fifoFiltersInUsed = false;
    @Getter
    UploadStatus parsingStatus;
    @Getter
    List<UploadResult.Message> parsingMessages;
    @Getter
    UploadStatus processingStatus;
    @Getter
    UploadStatus savingStatus;
    @Getter
    List<ProcessedActPosition> receipts;
    @Getter
    List<ProcessedActPosition> dispatches;

    @Autowired
    public TransshipmentActStageSharedUploaderManager(UploadDocumentParser uploadDocumentParser,
                                                      TransshipmentActUploadDtoConverter uploadDtoConverter,
                                                      TransshipmentActPositionsMerging transshipmentActPositionsMerging,
                                                      TransshipmentActPositionsFifoMerging
                                                             transshipmentActPositionsFifoMerging,
                                                      ParserUploadConfigurationService uploadConfigurationService,
                                                      TransshipmentActService transshipmentActService,
                                                      TransshipmentActDataProvider actDataProvider,
                                                      FifoActUploadedFilters filters,
                                                      CargoMovementService cargoMovementService,
                                                      UploadDocumentEventService uploadDocumentEventService,
                                                      TransshipmentActUploadService transshipmentActUploadService,
                                                      InventoryService inventoryService,
                                                      User currentUser,
                                                      UserService userService,
                                                      TransshipmentActPositionSavedMapper
                                                             transshipmentActPositionSavedMapper,
                                                      TransshipmentActsFileUploadEventProcessor
                                                                  fileUploadEventProcessor,
                                                      TransshipmentActPositionCopyStrategy
                                                             transshipmentActPositionCopyStrategy) {
        this.uploadDocumentParser = uploadDocumentParser;
        this.uploadDtoConverter = uploadDtoConverter;
        this.transshipmentActPositionsMerging = transshipmentActPositionsMerging;
        this.transshipmentActPositionsFifoMerging = transshipmentActPositionsFifoMerging;
        this.transshipmentActService = transshipmentActService;
        this.actDataProvider = actDataProvider;
        this.filters = filters;
        this.cargoMovementService = cargoMovementService;
        this.uploadDocumentEventService = uploadDocumentEventService;
        this.transshipmentActUploadService = transshipmentActUploadService;
        this.currentUser = userService.build(currentUser.getId(), true);
        this.uploadConfigurations = uploadConfigurationService.find(TRANSSHIPMENT_ACT_UPLOADS);
        this.transshipmentActPositionSavedMapper = transshipmentActPositionSavedMapper;
        this.fileUploadEventProcessor = fileUploadEventProcessor;
        this.inventoryService = inventoryService;
        this.transshipmentActPositionCopyStrategy = transshipmentActPositionCopyStrategy;
    }

    public String getFileName() {
        return event == null
                ? null
                : event.getFileName();
    }

    public String getUploadConfiguration() {
        return event == null || event.getUploadConfiguration() == null
                ? null
                : event.getUploadConfiguration().getName();
    }

    public int maxSize() {
        return MAX_FILE_SIZE_IN_BYTES;
    }

    public boolean isFileLoadingAvailable() {
        return mode == Mode.UPLOAD
                && !fileUploaded
                && !fifoFiltersInUsed;
    }

    public boolean isFiltersAvailable() {
        return mode == Mode.UPLOAD
                && fifoFiltersInUsed;
    }

    public boolean isSavingAvailable() {
        return mode == Mode.UPLOAD
                && (processingStatus == UploadStatus.PROCESSED
                    || processingStatus == UploadStatus.PARTIALLY_PROCESSED)
                && savingAvailable;
    }

    public boolean isFileReloadingAvailable() {
        return mode == Mode.UPLOAD && fileUploaded;
    }

    public boolean isParsingFailed() {
        return parsingStatus == UploadStatus.PARSING_ERROR;
    }

    public void upload() {
        //TODO: add validation message
        if (file == null || !StringUtils.hasText(file.getFileName())) {
            return;
        }

        uploadFile();
        parsing();

        if (isParsingFailed()) {
            fileUploaded = true;
            this.receipts = Collections.emptyList();
            this.dispatches = Collections.emptyList();

            fileUploadEventProcessor.processTransshipmentActsFileUploadEvent(buildActUploadEvent(parsingMessages));
            return;
        }

        actData = uploadDtoConverter.convert(dtos);

        if (!CollectionUtils.isEmpty(actData)) {
            if (checkEnabledFifo(actData)) {

                //В случае подбора по фифо ищем узел операции для фильтра,
                // на данный момент это узел из транспортного хаба, которому принадлежит
                // заданный по базе данных узел операции для конфигурации по фифо
                RouteNodeDto defaultOperationPoint = actData.stream()
                        .map(ConvertedData::getLoadingTransshipmentPointToReceipt)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException(
                                "Default value for operation point filter not found"
                        ));

                filters.setFiltersValues(defaultOperationPoint);
                fifoFiltersInUsed = true;
                return;
            }

            fileUploaded = true;
            processing(false);
        }
    }

    private boolean checkEnabledFifo(Collection<ConvertedData> transshipmentActsData) {
        return transshipmentActsData.stream()
                .findFirst()
                .map(ConvertedData::isEnabledFifo)
                .orElse(false);
    }

    public void save() {
        UploadDocumentStageDtoBuilder stageBuilder = UploadDocumentStageDto.builder()
                .type(SAVING)
                .startTimestamp(LocalDateTime.now());

        try {
            //TODO: save with check?
            transshipmentActService.saveActsChain(receiptActs.getActs(), dispatchActs.getActs());
            savingStatus = UploadStatus.SUCCESS;
        } catch (Exception e) {
            log.error("Exception on acts chain saving", e);
            savingStatus = UploadStatus.SYS_ERROR;
        }

        LocalDateTime processedTimestamp = LocalDateTime.now();

        stageBuilder.endTimestamp(processedTimestamp)
                .status(savingStatus);

        event.setProcessedTimestamp(processedTimestamp);
        event.setStatus(savingStatus);
        updateProcessingStatus(dtos, processedTimestamp);

        uploadDocumentEventService.save(event, stageBuilder.build(), dtos);

        savingAvailable = false;
        receiptActs.cleanActs();
        dispatchActs.cleanActs();
    }

    public void reset() {
        event = null;
        fileUploaded = false;
        fifoFiltersInUsed = false;
        savingAvailable = false;
        parsingStatus = null;
        parsingMessages = Collections.emptyList();
        processingStatus = null;
        savingStatus = null;
        receiptActs = new TransshipmentActsDataHolder();
        dispatchActs = new TransshipmentActsDataHolder();
    }

    public boolean showUploader() {
        reset();
        mode = Mode.UPLOAD;
        return true;
    }

    public boolean showHistory(UUID uploadDocumentEventId) throws JsonProcessingException {
        mode = Mode.HISTORY;
        fileUploaded = true;

        transshipmentActUploadService.findHistory(uploadDocumentEventId)
                .ifPresent(s -> {
                    event = s.getEvent();

                    parsingStatus = s.getParsingStatus();
                    parsingMessages = s.getParsingMessages();

                    processingStatus = s.getProcessingStatus();
                    receipts = s.getReceipts();
                    dispatches = s.getDispatches();

                    savingStatus = s.getSavingStatus();
                });
        return true;
    }

    private void uploadFile() {
        LocalDateTime uploadTimestamp = Instant.now().atZone(ZoneId.systemDefault()).toLocalDateTime();

        event = UploadDocumentEventDto.builder()
                .id(UUID.randomUUID())
                .fileName(file.getFileName())
                .contentType(file.getContentType())
                .size(file.getSize())
                .dataType(TRANSSHIPMENT_ACT_UPLOADS)
                .uploadUsername(currentUser.getUsername())
                .uploadUserCompanyCode(currentUser.getEnclosedInformation().getCompanyId())
                .uploadTimestamp(uploadTimestamp)
                .processedUsername(currentUser.getUsername())
                .uploadDocumentHeaderId(UUID.randomUUID())
                .source(UploadDocumentEventSource.MANUAL_LOAD)
                .sourceHost(Servlets.getRemoteAddr(Faces.getRequest()))
                .occurrenceTimestamp(uploadTimestamp)
                .build();
        content = file.getContent();

        file = null;
    }

    private void parsing() {
        UploadResult<Collection<TransshipmentActUploadDto>> parsingResult =
                uploadDocumentParser.parseData(event, uploadConfigurations, content, true, importQuietly());

        parsingStatus = parsingResult.getStatus();
        parsingMessages = new ArrayList<>(parsingResult.getMessages());

        dtos = parsingResult.getObject();
        dtos.removeIf(this::isEmptyRow);
    }

    /**
     * Проверка dto на предмет наличия информации для загрузки.
     */
    private boolean isEmptyRow(TransshipmentActUploadDto dto) {
        boolean enabledFifo = UploadUtils.extractBoolean(dto.getEnabledFifo(), false);

        boolean strictSelectionFailed = !enabledFifo
                && !StringUtils.hasText(dto.getVehicleNumber())
                && !StringUtils.hasText(dto.getWaybillNumber())
                && !StringUtils.hasText(dto.getDrainActDate());

        boolean fifoSelectionFailed = enabledFifo
                && !StringUtils.hasText(dto.getCustomsCargoDeclaration())
                && !StringUtils.hasText(dto.getLoadingActDate());

        if (strictSelectionFailed || fifoSelectionFailed) {
            log.debug("Empty string #{}", dto.getLineNumber());
            return true;
        }
        return false;
    }

    public void processingWithFilters() {
        fileUploaded = true;
        fifoFiltersInUsed = false;
        processing(true);
        filters.save();
    }

    private void processing(boolean enabledFifo) {
        final UploadDocumentStageDtoBuilder<ProcessingResult> stageBuilder =
                UploadDocumentStageDto.<ProcessingResult>builder()
                        .type(PROCESSING)
                        .startTimestamp(LocalDateTime.now());

        Collection<UploadResult<TransshipmentActDto>> importResults = new ArrayList<>();

        final ShipmentsHandler shipmentsHandler = new ShipmentsHandler();
        final UploadActsDestinationPointValidator destinationPointValidator = new UploadActsDestinationPointValidator();
        final List<PreprocessedPositionWrapper> preprocessedPositions = new ArrayList<>();
        fillPreprocessedPositions(preprocessedPositions, enabledFifo);

        TransshipmentActDataMerging transshipmentActDataMergeHelper = enabledFifo
                ? transshipmentActPositionsFifoMerging
                : transshipmentActPositionsMerging;

        Comparator<UploadAct> receiptComparator = getUploadActComparator(Operation.RECEIPT, enabledFifo);

        final Collection<UploadAct> receipts = actData.stream()
                .collect(groupingBy(UploadActGroupKey::buildDrainKey))
                .entrySet()
                .stream()
                .filter(e -> e.getKey().isValid())
                .map(e -> new UploadAct(e.getKey(), e.getValue(), receiptActs))
                .sorted(receiptComparator)
                .collect(toList());

        destinationPointValidator.configure(receipts);

        receipts.forEach(data -> {
            transshipmentActDataMergeHelper.merge(data,
                    destinationPointValidator,
                    shipmentsHandler,
                    Collections.emptyList(),
                    currentUser.getEnclosedInformation().getCompanyId(),
                    currentUser.getUsername());
            data.getSaved().forEach(act -> importResults.add(act.getImportStatus()));
        });

        Collection<UploadAct> dispatches = Collections.emptyList();

        if (!receiptActs.isActsMatchInspectorPermissions()) {
            receiptActs.cleanActs();
        } else {
            Comparator<UploadAct> dispatchComparator = getUploadActComparator(Operation.DISPATCH, enabledFifo);

            dispatches = actData.stream()
                    .collect(groupingBy(UploadActGroupKey::buildLoadKey))
                    .entrySet()
                    .stream()
                    .filter(e -> e.getKey().isValid())
                    .map(e -> new UploadAct(e.getKey(), e.getValue(), dispatchActs, receipts))
                    .sorted(dispatchComparator)
                    .collect(toList());

            destinationPointValidator.configure(dispatches);

            dispatches.forEach(data -> {
                transshipmentActDataMergeHelper.merge(data,
                        destinationPointValidator,
                        shipmentsHandler,
                        preprocessedPositions,
                        currentUser.getEnclosedInformation().getCompanyId(),
                        currentUser.getUsername());
                data.getSaved().forEach(act -> importResults.add(act.getImportStatus()));
            });

            if (!dispatchActs.isActsMatchInspectorPermissions()) {
                dispatchActs.cleanActs();
                receiptActs.cleanActs();
            }
        }

        processingStatus = resolveProcessingStatus(importResults);
        this.receipts = buildProcessedActPositions(receipts);
        this.dispatches = buildProcessedActPositions(dispatches);

        if (!receiptActs.isEmpty() || !dispatchActs.isEmpty()) {
            savingAvailable = true;
        }

        LocalDateTime processedTimestamp = LocalDateTime.now();
        String description = buildDescription(importResults);

        stageBuilder.endTimestamp(processedTimestamp)
                .status(processingStatus)
                .description(description)
                .details(ProcessingResult.of(this.receipts, this.dispatches));

        event.setProcessedTimestamp(processedTimestamp);
        event.setStatus(processingStatus);
        event.setDescription(description);
        updateProcessingStatus(dtos, processedTimestamp);

        uploadDocumentEventService.save(event, stageBuilder.build(), dtos);

        fileUploadEventProcessor.processTransshipmentActsFileUploadEvent(buildActUploadEvent());
    }

    private TransshipmentActsFileUploadEvent buildActUploadEvent() {
        return buildActUploadEvent(Collections.emptyList());
    }

    private TransshipmentActsFileUploadEvent buildActUploadEvent(List<UploadResult.Message> errors) {
        EnumMap<ActionType, List<ProcessedAct>> processedActs = new EnumMap<>(ActionType.class) {{
                put(ActionType.RECEIPT, getProcessedActs(receipts));
                put(ActionType.DISPATCH, getProcessedActs(dispatches));
            }};

        return TransshipmentActsFileUploadEvent.builder()
                .uploadDateTime(event.getUploadTimestamp())
                .fullName(currentUser.getFullName())
                .fileName(event.getFileName())
                .processedActs(processedActs)
                .errors(errors)
                .build();
    }

    private List<ProcessedAct> getProcessedActs(Collection<ProcessedActPosition> positions) {
        return positions.stream()
                .map(ProcessedActPosition::getAct)
                .distinct()
                .collect(toList());
    }

    private void fillPreprocessedPositions(List<PreprocessedPositionWrapper> preprocessedPositions,
                                           boolean enabledFifo) {
        if (enabledFifo) {
            TransshipmentActSearchCriteria searchCriteria = buildFifoActsSearchCriteria();

            var existedPositions = transshipmentActService.getActs(searchCriteria)
                    .stream()
                    .flatMap(a -> a.getPositions().stream())
                    .filter(p -> !p.isDeleted())
                    .peek(p -> p.setPreviousTransshipmentAct(p.getTransshipmentAct()))
                    .peek(p -> p.setSourceId(p.getId()))
                    .collect(Collectors.toList());

            Set<UUID> actIds = existedPositions.stream()
                    .map(TransshipmentActPositionDto::getTransshipmentAct)
                    .map(TransshipmentActDto::getId)
                    .collect(toSet());

            // Заполнение строк с позициями актов приема, у которых есть остаток к распределению.
            // Копирование с проставлением нового id используется для предотвращения проблем с идентификацией сущности.
            preprocessedPositions.addAll(cargoMovementService.calculatePositionsVolumes(actIds, existedPositions)
                    .stream()
                    .map(transshipmentActPositionCopyStrategy::copyAsNew)
                    .map(PreprocessedPositionWrapper::new)
                    .collect(toList()));

            var inventoryPositionSearchCriteria = buildInventorySurplusBalanceSearchCriteria();

            // Заполнение позиций излишков, приравненных к позициям акта приема
            preprocessedPositions.addAll(inventoryService.getInventorySurplusBalance(inventoryPositionSearchCriteria)
                    .stream()
                    .map(actDataProvider::buildPositionBySurplus)
                    .peek(p -> p.getPreviousTransshipmentAct().setId(null))
                    .map(p -> new PreprocessedPositionWrapper(p, true))
                    .collect(toList()));
        }
    }

    private TransshipmentActSearchCriteria buildFifoActsSearchCriteria() {
        return TransshipmentActSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .dateSince(filters.getSinceDate())
                .dateTill(filters.getTillDate())
                .producerId(extractField(filters.getProducer(), CounterpartyDto::getId))
                .materialId(filters.getMtr().getId())
                .transshipmentPointId(filters.getOperationPoint().getId())
                .onlyActive(true)
                .build();
    }

    private InventorySurplusBalanceSearchCriteria buildInventorySurplusBalanceSearchCriteria() {
        return new InventorySurplusBalanceSearchCriteria(
                filters.getOperationPoint().getId(),
                filters.getMtr().getId(),
                CargoType.OIL_PRODUCT,
                filters.getSinceDate(),
                filters.getTillDate(),
                extractField(filters.getProducer(), CounterpartyDto::getId));
    }

    private Comparator<UploadAct> getUploadActComparator(Operation operation, boolean enabledFifo) {
        if (operation == Operation.RECEIPT || !enabledFifo) {
            return comparing(UploadAct::getPriority, nullsLast(naturalOrder()));
        }
        return comparing(UploadAct::getDate, nullsLast(naturalOrder()))
                .thenComparing(fifoUploadActNumberComparator());
    }

    private Comparator<UploadAct> fifoUploadActNumberComparator() {
        return (firstAct, secondAct) -> {
            String firstActNumber = firstAct.getNumber();
            String secondActNumber = secondAct.getNumber();

            if (!isNumeric(firstActNumber) && !isNumeric(secondActNumber)) {
                return firstActNumber.compareTo(secondActNumber);
            }
            if (isNumeric(firstActNumber) && isNumeric(secondActNumber)) {
                return Integer.valueOf(firstActNumber).compareTo(Integer.valueOf(secondActNumber));
            }
            return isNumeric(firstActNumber) ? -1 : 1;
        };
    }

    private List<ProcessedActPosition> buildProcessedActPositions(
            Collection<UploadAct> transshipmentActData) {
        return transshipmentActData.stream()
                .flatMap(i -> {
                    List<ProcessedActPosition> positions =
                            transshipmentActPositionSavedMapper.map(i, this::buildImportResultMessage);
                    return positions.stream();
                })
                .distinct()
                .collect(toList());
    }

    private String buildImportResultMessage(UploadResult.Message message) {
        if (StringUtils.hasText(message.getField())) {
            return message.getField() + ": " + message.getMessage();
        }
        return message.getMessage();
    }

    private UploadStatus resolveProcessingStatus(Collection<UploadResult<TransshipmentActDto>> importResults) {
        if (isSysErrors(importResults)) {
            return UploadStatus.SYS_ERROR;
        } else if (allErrors(importResults)) {
            return UploadStatus.PROCESSING_ERROR;
        } else if (hasErrors(importResults)) {
            return UploadStatus.PARTIALLY_PROCESSED;
        } else {
            return UploadStatus.PROCESSED;
        }
    }

    private <T> boolean isSysErrors(Collection<UploadResult<T>> uploadResults) {
        return !CollectionUtils.isEmpty(uploadResults)
                && uploadResults
                        .stream()
                        .allMatch(s -> s.getStatus() == UploadStatus.SYS_ERROR);
    }

    private <T> boolean allErrors(Collection<UploadResult<T>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<T>>emptyList())
                .stream()
                .allMatch(UploadResult::hasErrors);
    }

    private <T> boolean hasErrors(Collection<UploadResult<T>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<T>>emptyList())
                .stream()
                .anyMatch(UploadResult::hasErrors);
    }

    private String buildDescription(Collection<UploadResult<TransshipmentActDto>> importResult) {
        StringJoiner descriptionBuilder = new StringJoiner(System.lineSeparator());

        if (!CollectionUtils.isEmpty(parsingMessages)) {
            descriptionBuilder.add(buildParsingMessagesText());
        }
        importResult.forEach(r -> descriptionBuilder.add(r.getMessagesText()));

        return descriptionBuilder.toString();
    }

    private String buildParsingMessagesText() {
        return parsingMessages.stream()
                .map(m -> m.getType() + ": " + m.getMessage())
                .collect(Collectors.joining(System.lineSeparator()));
    }

    private void updateProcessingStatus(Collection<TransshipmentActUploadDto> uploadData,
                                        LocalDateTime processingTimestamp) {
        uploadData.forEach(f -> {
            f.setProcessingStatus(UploadDocumentContentDto.Status.PROCESSED);
            f.setProcessingTimestamp(processingTimestamp);
        });
    }

    private enum Mode {
        UPLOAD,
        HISTORY
    }
}
