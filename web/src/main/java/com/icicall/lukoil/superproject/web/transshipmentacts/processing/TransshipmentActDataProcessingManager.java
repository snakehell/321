package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActPositionMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import com.icicall.lukoil.superproject.upload.files.importer.UploadConfigurationService;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentParseProcessor;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.primefaces.model.file.UploadedFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TRANSSHIPMENT_ACT_UPLOADS;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isNumeric;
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
public class TransshipmentActDataProcessingManager {
    final UploadDocumentParseProcessor parser;
    final TransshipmentActDataConverter transshipmentActDataConverter;
    final TransshipmentActPositionsMerging transshipmentActPositionsMerging;
    final TransshipmentActPositionsFifoMerging transshipmentActPositionsFifoMerging;
    final TransshipmentActService transshipmentActService;
    final CargoMovementService cargoMovementService;
    final FifoActUploadedFilters filters;
    final UploadDocumentEventService uploadDocumentEventService;
    final User currentUser;
    final List<UploadConfigurationDto<TransshipmentActUploadDto>> uploadConfigurations;
    final TransshipmentActPositionMapper transshipmentActPositionMapper;
    final TransshipmentActPositionSavedMapper transshipmentActPositionSavedMapper;
    final TransshipmentActsFileUploadEventListener fileUploadEventListener;
    final InventoryService inventoryService;
    final ResourceBundle transshipmentActsBundle;
    final ProcessingPositionCopyStrategy processingPositionCopyStrategy;

    UploadDocumentEventDto event;
    byte[] content;
    TransshipmentActsDataHolder receiptActs;
    TransshipmentActsDataHolder dispatchActs;
    Collection<TransshipmentActUploadDto> dtos;
    Collection<TransshipmentActData> actData;
    boolean savingAvailable = false;

    @Getter
    @Setter
    UploadedFile file;

    @Getter
    boolean fileUploaded = false;
    @Getter
    boolean fifoFiltersInUsed = false;
    @Getter
    UploadDocumentEventStatus parsingStatus;
    @Getter
    List<UploadResult.Message> parsingMessages;
    @Getter
    UploadDocumentEventStatus processingStatus;
    @Getter
    List<ProcessedActPosition> receipts;
    @Getter
    List<ProcessedActPosition> dispatches;

    @Autowired
    public TransshipmentActDataProcessingManager(UploadDocumentParseProcessor parser,
                                                 TransshipmentActDataConverter transshipmentActDataConverter,
                                                 TransshipmentActPositionsMerging transshipmentActPositionsMerging,
                                                 TransshipmentActPositionsFifoMerging
                                                             transshipmentActPositionsFifoMerging,
                                                 UploadConfigurationService uploadConfigurationService,
                                                 TransshipmentActService transshipmentActService,
                                                 FifoActUploadedFilters filters,
                                                 CargoMovementService cargoMovementService,
                                                 UploadDocumentEventService uploadDocumentEventService,
                                                 InventoryService inventoryService,
                                                 User currentUser,
                                                 UserService userService,
                                                 TransshipmentActPositionMapper transshipmentActPositionMapper,
                                                 TransshipmentActPositionSavedMapper
                                                             transshipmentActPositionSavedMapper,
                                                 TransshipmentActsFileUploadEventListener fileUploadEventListener,
                                                 ResourceBundle transshipmentActsBundle,
                                                 ProcessingPositionCopyStrategy processingPositionCopyStrategy) {
        this.parser = parser;
        this.transshipmentActDataConverter = transshipmentActDataConverter;
        this.transshipmentActPositionsMerging = transshipmentActPositionsMerging;
        this.transshipmentActPositionsFifoMerging = transshipmentActPositionsFifoMerging;
        this.transshipmentActService = transshipmentActService;
        this.filters = filters;
        this.cargoMovementService = cargoMovementService;
        this.uploadDocumentEventService = uploadDocumentEventService;
        this.currentUser = userService.build(currentUser.getId(), true);
        this.uploadConfigurations = uploadConfigurationService.find(TRANSSHIPMENT_ACT_UPLOADS);
        this.transshipmentActPositionMapper = transshipmentActPositionMapper;
        this.transshipmentActPositionSavedMapper = transshipmentActPositionSavedMapper;
        this.fileUploadEventListener = fileUploadEventListener;
        this.inventoryService = inventoryService;
        this.transshipmentActsBundle = transshipmentActsBundle;
        this.processingPositionCopyStrategy = processingPositionCopyStrategy;
    }

    public String getFileName() {
        return event == null
                ? null
                : event.getFileName();
    }

    public int maxSize() {
        return MAX_FILE_SIZE_IN_BYTES;
    }

    public boolean isSavingAvailable() {
        return parsingStatus == UploadDocumentEventStatus.PARSED && savingAvailable;
    }

    public void upload() {
        reset();
        uploadFile();

        dtos = parsing();
        Collection<TransshipmentActData> transshipmentActData = transshipmentActDataConverter.convert(dtos);

        if (!CollectionUtils.isEmpty(transshipmentActData)) {
            if (checkEnabledFifo(transshipmentActData)) {

                //В случае подбора по фифо ищем узел операции для фильтра,
                // на данный момент это узел из транспортного хаба, которому принадлежит
                // заданный по базе данных узел операции для конфигурации по фифо
                RouteNode defaultOperationPoint = transshipmentActData.stream()
                        .map(TransshipmentActData::getLoadingTransshipmentPointToReceipt)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException(
                                "Default value for operation point filter not found"
                        ));

                filters.setFiltersValues(defaultOperationPoint);
                fifoFiltersInUsed = true;
                actData = transshipmentActData;
                return;
            }

            fileUploaded = true;
            processing(transshipmentActData, false);
        }
    }

    private boolean checkEnabledFifo(Collection<TransshipmentActData> transshipmentActsData) {
        return transshipmentActsData.stream()
                .findFirst()
                .map(TransshipmentActData::isEnabledFifo)
                .orElse(false);
    }

    private TransshipmentActsFileUploadEvent buildActUploadEvent() {
        Map<ActionType, List<ProcessedAct>> processedActs = Stream.concat(
                        mapToPairStream(receipts, ActionType.RECEIPT),
                        mapToPairStream(dispatches, ActionType.DISPATCH)
                )
                .collect(Collectors.groupingBy(
                        Pair::getFirst,
                        Collectors.mapping(Pair::getSecond, Collectors.toList())
                ));

        return TransshipmentActsFileUploadEvent.builder()
                .uploadDateTime(event.getUploadTimestamp())
                .fullName(currentUser.getFullName())
                .fileName(event.getFileName())
                .processedActs(processedActs)
                .build();
    }

    private Stream<Pair<ActionType, ProcessedAct>> mapToPairStream(Collection<ProcessedActPosition> positions,
                                                                   ActionType actionType) {
        return positions.stream()
                .map(ProcessedActPosition::getAct)
                .distinct()
                .map(act -> Pair.of(actionType, act));
    }

    public void save() {
        receiptActs.getActs()
                .forEach(a -> receiptActs.addAct(transshipmentActService.save(a)));

        dispatchActs.getActs()
                .forEach(act -> {
                    act.getPositions()
                            .stream()
                            .filter(p -> p.getPreviousTransshipmentAct() != null)
                            .forEach(p -> receiptActs.findAct(p.getPreviousTransshipmentAct().getId())
                                    .ifPresent(p::setPreviousTransshipmentAct));
                    dispatchActs.addAct(transshipmentActService.save(act));
                });

        event.setProcessedTimestamp(LocalDateTime.now());
        addProcessingTimestamp(dtos, event.getProcessedTimestamp());

        uploadDocumentEventService.save(event, dtos);
        uploadDocumentEventService.saveUploadedFile(event, content);
        savingAvailable = false;
    }

    public void reset() {
        fileUploaded = false;
        fifoFiltersInUsed = false;
        savingAvailable = false;
        parsingStatus = null;
        parsingMessages = Collections.emptyList();
        processingStatus = null;
        receiptActs = new TransshipmentActsDataHolder();
        dispatchActs = new TransshipmentActsDataHolder();
    }

    private void uploadFile() {
        event = UploadDocumentEventDto.builder()
                .fileName(file.getFileName())
                .contentType(file.getContentType())
                .size(file.getSize())
                .dataType(TRANSSHIPMENT_ACT_UPLOADS)
                .uploadUsername(currentUser.getUsername())
                .uploadTimestamp(Instant.now().atZone(ZoneId.systemDefault()).toLocalDateTime())
                .processedUsername(currentUser.getUsername())
                .uploadDocumentHeaderId(UUID.randomUUID())
                .source(UploadDocumentEventSource.MANUAL_LOAD)
                .build();
        content = file.getContent();

        file = null;
    }

    private Collection<TransshipmentActUploadDto> parsing() {
        UploadResult<Collection<TransshipmentActUploadDto>> parsingResult =
                parser.process(event, uploadConfigurations, content);

        parsingStatus = parsingResult.getStatus();
        parsingMessages = new ArrayList<>(parsingResult.getMessages());

        Collection<TransshipmentActUploadDto> dtos = parsingResult.getObject();
        addParsingStatus(dtos, parsingResult.hasErrors(), parsingResult.getMessagesText());

        return dtos;
    }

    public void processingWithFilters() {
        fileUploaded = true;
        fifoFiltersInUsed = false;
        processing(actData, true);
        filters.save();
    }

    private void processing(Collection<TransshipmentActData> transshipmentActsData,
                            boolean enabledFifo) {
        Collection<Status<TransshipmentAct>> statuses = new ArrayList<>();

        final List<PreprocessedPositionWrapper> preprocessedPositions = new ArrayList<>();

        if (enabledFifo) {
            TransshipmentActSearchCriteria searchCriteria = buildFifoActsSearchCriteria();

            var existedPositions = transshipmentActService.getActs(searchCriteria)
                    .stream()
                    .flatMap(a -> a.getPositions().stream())
                    .filter(p -> !p.isDeleted())
                    .peek(p -> p.setPreviousTransshipmentAct(p.getTransshipmentAct()))
                    .collect(Collectors.toList());

            Set<UUID> actIds = existedPositions.stream()
                    .map(TransshipmentActPositionDto::getTransshipmentAct)
                    .map(TransshipmentActDto::getId)
                    .collect(toSet());

            // Заполнение строк с позициями актов приема, у которых есть остаток к распределению.
            // Копирование с проставлением нового id используется для предотвращения проблем с идентификацией сущности.
            preprocessedPositions.addAll(cargoMovementService.calculatePositionsVolumes(actIds, existedPositions)
                    .stream()
                    .map(transshipmentActPositionMapper::mapToEntity)
                    .map(processingPositionCopyStrategy::copy)
                    .peek(p -> p.setId(UUID.randomUUID()))
                    .map(PreprocessedPositionWrapper::new)
                    .collect(toList()));

            var inventoryPositionSearchCriteria = buildInventorySurplusBalanceSearchCriteria();

            // Заполнение позиций излишков, приравненных к позициям акта приема
            preprocessedPositions.addAll(inventoryService.getInventorySurplusBalance(inventoryPositionSearchCriteria)
                    .stream()
                    .map(inv -> transshipmentActService.buildPositionBySurplus(inv,
                            transshipmentActsBundle.getString("inventoryStubActNumberFormat")))
                    .map(transshipmentActPositionMapper::mapToEntity)
                    .peek(p -> p.getPreviousTransshipmentAct().setId(null))
                    .map(p -> new PreprocessedPositionWrapper(p, true))
                    .collect(toList()));
        }

        TransshipmentActDataMerging transshipmentActDataMergeHelper = enabledFifo
                ? transshipmentActPositionsFifoMerging
                : transshipmentActPositionsMerging;

        Comparator<UploadAct> receiptComparator = getUploadActComparator(Operation.RECEIPT, enabledFifo);

        final Collection<UploadAct> receipts = transshipmentActsData.stream()
                .collect(groupingBy(UploadActGroupKey::buildDrainKey))
                .entrySet()
                .stream()
                .filter(e -> e.getKey().isValid())
                .map(e -> new UploadAct(e.getKey(), e.getValue(), receiptActs))
                .sorted(receiptComparator)
                .peek(data -> {
                    transshipmentActDataMergeHelper.merge(data,
                            Collections.emptyList(),
                            currentUser.getEnclosedInformation().getCompanyId(),
                            currentUser.getUsername());
                    data.getSaved().forEach(act -> statuses.add(act.getImportStatus()));
                })
                .collect(toList());

        Collection<UploadAct> dispatches = Collections.emptyList();

        boolean receiptsActDoNotMatchInspectorPermissions = receipts.stream()
                .anyMatch(uploadAct -> !uploadAct.isActMatchInspectorPermissions());

        if (receiptsActDoNotMatchInspectorPermissions) {
            receiptActs.cleanActs();
        } else {
            Comparator<UploadAct> dispatchComparator = getUploadActComparator(Operation.DISPATCH, enabledFifo);

            dispatches = transshipmentActsData.stream()
                    .collect(groupingBy(UploadActGroupKey::buildLoadKey))
                    .entrySet()
                    .stream()
                    .filter(e -> e.getKey().isValid())
                    .map(e -> new UploadAct(e.getKey(), e.getValue(), dispatchActs, receipts))
                    .sorted(dispatchComparator)
                    .peek(data -> {
                        transshipmentActDataMergeHelper.merge(data,
                                preprocessedPositions,
                                currentUser.getEnclosedInformation().getCompanyId(),
                                currentUser.getUsername());
                        data.getSaved().forEach(act -> statuses.add(act.getImportStatus()));
                    })
                    .collect(toList());

            boolean dispatchesActMatchInspectorPermissions = dispatches.stream()
                    .anyMatch(uploadAct -> !uploadAct.isActMatchInspectorPermissions());

            if (dispatchesActMatchInspectorPermissions) {
                dispatchActs.cleanActs();
                receiptActs.cleanActs();
            }
        }

        UploadResult.CollectionBuilder<UUID> importResultBuilder = UploadResult.collectionBuilder();

        statuses.forEach(status -> {
            UUID id = status.getResult()
                    .map(TransshipmentAct::getId)
                    .orElse(null);
            status.getMessages().forEach(m -> addImportMessage(m, id, importResultBuilder));
            if (status.hasErrors()) {
                importResultBuilder.withStatus(UploadDocumentEventStatus.PROCESSING_ERROR, id);
            } else {
                importResultBuilder.withStatus(UploadDocumentEventStatus.SUCCESS, id);
            }
        });

        Collection<UploadResult<UUID>> importResults = importResultBuilder.build();

        processingStatus = resolveProcessingStatus(importResults);

        event.setStatus(processingStatus);
        event.setDescription(buildDescription(importResults));
        addProcessingStatus(dtos, importResults);

        this.receipts = buildProcessedActPositions(receipts);
        this.dispatches = buildProcessedActPositions(dispatches);

        if (!receiptActs.isEmpty() || !dispatchActs.isEmpty()) {
            savingAvailable = true;
        }

        fileUploadEventListener.processTransshipmentActsFileUploadEvent(buildActUploadEvent());
    }

    private TransshipmentActSearchCriteria buildFifoActsSearchCriteria() {
        return TransshipmentActSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .dateSince(filters.getSinceDate())
                .dateTill(filters.getTillDate())
                .producerId(extractField(filters.getProducer(), CounterpartyDto::getId))
                .materialId(filters.getMtr().getId())
                .transshipmentPointId(filters.getOperationPoint().getId())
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
                .collect(toList());
    }

    private void addImportMessage(Status.Message message,
                                  UUID id,
                                  UploadResult.CollectionBuilder<UUID> importResultBuilder) {
        switch (message.getType()) {
            case INFO:
                importResultBuilder.addInfo(buildImportResultMessage(message), id);
                break;
            case WARNING:
                importResultBuilder.addWarning(buildImportResultMessage(message), id);
                break;
            case ERROR:
                importResultBuilder.addError(buildImportResultMessage(message), id);
                break;
            default:
                throw new IllegalArgumentException("Unknown message type: " + message.getType());
        }
    }

    private String buildImportResultMessage(Status.Message message) {
        if (StringUtils.hasText(message.getMarker())) {
            return message.getMarker() + ": " + message.getMessage();
        }
        return message.getMessage();
    }

    private UploadDocumentEventStatus resolveProcessingStatus(Collection<UploadResult<UUID>> importResults) {
        if (isSysErrors(importResults)) {
            return UploadDocumentEventStatus.SYS_ERROR;
        } else if (hasErrors(importResults)) {
            return UploadDocumentEventStatus.PROCESSING_ERROR;
        } else {
            return UploadDocumentEventStatus.SUCCESS;
        }
    }

    private <T> boolean isSysErrors(Collection<UploadResult<T>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<T>>emptyList())
                .stream()
                .allMatch(s -> s.getStatus() == UploadDocumentEventStatus.SYS_ERROR);
    }

    private <T> boolean hasErrors(Collection<UploadResult<T>> uploadResults) {
        return Objects.requireNonNullElse(uploadResults, Collections.<UploadResult<T>>emptyList())
                .stream()
                .anyMatch(UploadResult::hasErrors);
    }

    private String buildDescription(Collection<UploadResult<UUID>> importResult) {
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

    private void addParsingStatus(Collection<TransshipmentActUploadDto> uploadData,
                                  boolean parsingFailed,
                                  String parsingMessage) {
        UploadDocumentContentDto.Status status;

        if (parsingFailed) {
            status = UploadDocumentContentDto.Status.UPLOAD_FAILED;
        } else {
            status = UploadDocumentContentDto.Status.UPLOADED;
        }

        uploadData.forEach(f -> {
            f.setProcessingStatus(status);
            f.setProcessingDescription(parsingMessage);
        });
    }

    private void addProcessingStatus(Collection<TransshipmentActUploadDto> uploadData,
                                     Collection<UploadResult<UUID>> importResults) {
        uploadData.forEach(f -> {
            UploadDocumentContentDto.Status status;
            String description = f.getProcessingDescription();

            Optional<UploadResult<UUID>> dtoImportResult = importResults.stream()
                    .filter(r -> Objects.equals(r.getObject(), f.getId()))
                    .findFirst()
                    .or(() -> importResults.stream().findFirst());
            if (dtoImportResult.isEmpty()) {
                status = UploadDocumentContentDto.Status.FAILED;
            } else {
                status = dtoImportResult.get().getStatus() == UploadDocumentEventStatus.PROCESSING_ERROR
                        ? UploadDocumentContentDto.Status.FAILED
                        : UploadDocumentContentDto.Status.PROCESSED;
                if (StringUtils.hasText(description)) {
                    description += System.lineSeparator();
                }
                description += dtoImportResult.get().getMessagesText();
            }

            f.setProcessingStatus(status);
            f.setProcessingDescription(description);
        });
    }

    private void addProcessingTimestamp(Collection<TransshipmentActUploadDto> uploadData,
                                        LocalDateTime processingTimestamp) {
        uploadData.forEach(f -> f.setProcessingTimestamp(processingTimestamp));
    }

    @Value
    @Builder
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class ProcessedAct {
        Boolean importFailed;
        Action action;
        @EqualsAndHashCode.Include
        UUID id;
        String number;
        LocalDate date;
        @Builder.Default
        List<String> messages = new ArrayList<>();

        public String getMessage() {
            return String.join(", ", messages);
        }
    }

    @Value
    @Builder
    public static class ProcessedActPosition {
        UUID id;
        ShipmentDto shipment;
        String containerNumber;
        PlanBatchDto planBatch;
        TankerloadPositionDto tankerloadPosition;
        InventoryPositionDto inventoryPositionSurplus;
        BigDecimal value;
        String customsCargoDeclaration;
        String previousActNumber;
        LocalDate previousActDate;
        ProcessedAct act;
    }
}
