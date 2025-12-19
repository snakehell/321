package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActDataProvider;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.Action;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActNextStageAmount;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActPositionSaved;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActSaved;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE;
import static com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType.LOADING_ORDER;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isBlank;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ACT_POSITION_CCD_MISMATCHED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ARRIVAL_DATE_NOT_DETERMINED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.DATES_MISMATCHED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.DUPLICATES_FOUND;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.FOUND_LEFTOVER;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.INCORRECT_ACT_POSITION_AMOUNT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NOT_ENOUGH_ACT_VOLUME;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NO_NOMINATION_FOR_CARGO_INSPECTION;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.OF_DISPATCH;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.OF_RECEIPT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.PERIOD_CLOSED_FOR_CHANGES;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.RECEIPT_DATE_IS_AFTER_DISPATCH_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.RECEIPT_INCORRECT_PROCESSED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPMENT_ALREADY_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SPLIT_SHIPMENTS_IN_DIFFERENT_RECEIPTS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TRANSSHIPMENT_ACTS_UPDATES_DISABLED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_VEHICLE_NUMBER;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT;
import static java.text.MessageFormat.format;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Objects.requireNonNullElse;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActPositionsMerging extends AbstractTransshipmentActDataMerging {
    TransshipmentActs transshipmentActs;
    ShipmentService shipmentService;
    DateTimeFormatter dateFormatter;

    public TransshipmentActPositionsMerging(ResourceBundle filesImporterMessagesBundle,
                                            TransshipmentActService transshipmentActService,
                                            TankerloadService tankerloadService,
                                            TransportHubService transportHubService,
                                            TransshipmentActBuilder transshipmentActBuilder,
                                            InspectorPermissionsService inspectorPermissionsService,
                                            TransshipmentActs transshipmentActs,
                                            ShipmentService shipmentService,
                                            TransshipmentActDataProvider actDataProvider) {
        super(transshipmentActService,
                tankerloadService,
                filesImporterMessagesBundle,
                transshipmentActBuilder,
                inspectorPermissionsService,
                transportHubService,
                actDataProvider);

        this.transshipmentActs = transshipmentActs;
        this.shipmentService = shipmentService;
        this.dateFormatter = DateUtils.getDateFormatter();
    }

    @Override
    public void merge(UploadAct uploadAct,
                      UploadActsDestinationPointValidator destinationPointValidator,
                      ShipmentsHandler shipmentsHandler,
                      List<PreprocessedPositionWrapper> preprocessedPositions,
                      String userCompanyId,
                      String userName) {
        validateUploadData(uploadAct);

        if (uploadAct.hasErrors()) {
            uploadAct.allFailed();
            return;
        }

        Set<UUID> remainsFailedActs = new HashSet<>();
        Map<ActKey, TransshipmentActSaved> createdActs = new HashMap<>();

        val modifyingActs =
                merge(uploadAct, destinationPointValidator, shipmentsHandler, remainsFailedActs, createdActs, userName);

        modifyingActs.forEach(act -> {
            if (!uploadAct.isMarkedInspectorPermissionViolation()) {
                boolean actMatchForPermissions = checkActMatchForPermissions(act, userCompanyId);

                if (!actMatchForPermissions) {
                    val message = format(
                            filesImporterMessagesBundle.getString(NO_NOMINATION_FOR_CARGO_INSPECTION),
                            userName);
                    act.getSavedAct()
                            .getImportStatusBuilder()
                            .addError(Category.ENTITY_MISMATCH_STATE, message);
                    uploadAct.markedInspectorPermissionViolation();
                }
            }
        });

        if (remainsFailedActs.isEmpty()) {
            modifyingActs.forEach(a -> processAct(uploadAct, a));
        } else {
            uploadAct.allFailed();
        }
    }

    private Collection<ModifyingAct> merge(UploadAct uploadAct,
                                           UploadActsDestinationPointValidator destinationPointValidator,
                                           ShipmentsHandler shipmentsHandler,
                                           Set<UUID> remainsFailedActs,
                                           Map<ActKey, TransshipmentActSaved> createdActs,
                                           String userName) {
        List<UploadActPosition> positions = uploadAct.buildPositions();

        for (UploadActPosition position : positions) {
            List<ShipmentDto> shipments =
                    shipmentsHandler.findShipments(buildShipmentSearchCriteria(position), this::findShipments);
            sortShipments(shipments);
            position.setShipments(shipments);

            if (shipments.isEmpty()) {
                String messageDetails;

                UploadResult.Builder<TransshipmentActDto> status =
                        find(createdActs, ActKey.empty(), () -> buildEmpty(uploadAct))
                                .getImportStatusBuilder();

                if (isBlank(position.getWaybillNumber()) && isBlank(position.getShipmentDate())) {
                    messageDetails = String.format("№%s", position.getVehicleNumber());
                } else {
                    messageDetails = format(filesImporterMessagesBundle.getString("formattedShipmentData"),
                            position.getVehicleNumber(),
                            position.getWaybillNumber(),
                            position.getShipmentDate());
                }

                status.addError(Category.MISSING_ENTITY,
                        Fields.waybillNumber,
                        position.getWaybillNumber(),
                        format(filesImporterMessagesBundle.getString(UNKNOWN_VEHICLE_NUMBER), messageDetails));
            }
        }

        if (uploadAct.hasErrors()) {
            uploadAct.allFailed();
            return Collections.emptyList();
        }

        Map<UUID, ModifyingAct> modifiedActs = new HashMap<>();

        positions.forEach(p -> mergePosition(uploadAct,
                p,
                destinationPointValidator,
                shipmentsHandler,
                remainsFailedActs,
                createdActs,
                modifiedActs));

        val modifyingActs = modifiedActs.values();
        modifyingActs.removeIf(Objects::isNull);
        modifyingActs.forEach(a -> mergeAct(a, uploadAct, userName));

        return modifyingActs;
    }

    private void validateUploadData(UploadAct uploadAct) {
        final Set<ConvertedData> verifier = new HashSet<>();
        UploadResult.Builder<TransshipmentActDto> status = null;
        Map<UniqueShipmentData, BigDecimal> uniqueShipmentData = new HashMap<>();
        Set<UniquePositionData> uniquePositionData = new HashSet<>();

        if (uploadAct.getShipmentCondition() == null) {
            status = buildEmpty(uploadAct).getImportStatusBuilder();

            UploadAct.EntityField<ShipmentConditionDto> actShipmentCondition =
                    uploadAct.getShipmentConditionField();
            if (actShipmentCondition.isEmpty()) {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        actShipmentCondition.getFieldName(),
                        null,
                        filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            }
        }

        boolean missingUom = false;

        for (ConvertedData convertedData : uploadAct.getSource()) {
            if (convertedData.getUom() == null) {
                missingUom = true;
            }

            boolean massDataError = false;

            if (uploadAct.getOperation() == Operation.RECEIPT) {
                if (convertedData.getDrainActAmount() == null && !convertedData.isEnabledFullDrain()) {
                    //TODO: add error
                } else if (convertedData.isShipmentDocumentRestricted()) {
                    UniqueShipmentData shipmentData = new UniqueShipmentData(null,
                            null,
                            convertedData.getWaybillNumber(),
                            convertedData.getVehicleNumber(),
                            null);
                    BigDecimal positionAmount = convertedData.getDrainActAmount();

                    BigDecimal shipmentAmount = uniqueShipmentData.put(shipmentData, positionAmount);
                    massDataError = positionAmount != null
                            && shipmentAmount != null
                            && positionAmount.compareTo(shipmentAmount) != 0;
                }
            }

            if (uploadAct.getOperation() == Operation.DISPATCH) {
                if (convertedData.getLoadingActAmount() == null) {
                    //TODO: add error
                } else {
                    UUID previousActId = uploadAct.findPreviousAct(convertedData.getDtoId())
                            .map(TransshipmentActDto::getId)
                            .orElse(null);

                    UniquePositionData positionData = UniquePositionData.builder()
                            .drainTillDate(convertedData.getDrainTillDate())
                            .drainActDate(convertedData.getDrainTillDate())
                            .waybillNumber(convertedData.getWaybillNumber())
                            .vehicleNumber(convertedData.getVehicleNumber())
                            .containerNumber(convertedData.getLoadingContainerNumber())
                            .customsCargoDeclaration(convertedData.getCustomsCargoDeclaration())
                            .previousActId(previousActId)
                            .build();

                    if (!uniquePositionData.add(positionData)) {
                        massDataError = true;
                    }
                }
            }

            boolean duplicate = isDuplicate(convertedData, verifier);

            if (duplicate || massDataError) {
                if (status == null) {
                    status = buildEmpty(uploadAct).getImportStatusBuilder();
                }

                String waybillNumber = requireNonNullElse(convertedData.getWaybillNumber(), "");
                String shipmentDate = requireNonNullElse(convertedData.getShipmentDate(),  "");

                if (duplicate) {
                    String messageDetails = format(
                            filesImporterMessagesBundle.getString("formattedShipmentDataWithString"),
                            convertedData.getLineNumber(),
                            waybillNumber,
                            shipmentDate);

                    status.addError(Category.ENTITY_MISMATCH_STATE,
                            format(filesImporterMessagesBundle.getString(DUPLICATES_FOUND), messageDetails));
                }

                if (massDataError && !duplicate) {
                    String messageDetails;

                    if (isBlank(waybillNumber) && isBlank(shipmentDate)) {
                        messageDetails = String.format("№%s", convertedData.getVehicleNumber());
                    } else {
                        messageDetails = format(filesImporterMessagesBundle.getString("formattedShipmentData"),
                                convertedData.getVehicleNumber(),
                                waybillNumber,
                                shipmentDate);
                    }

                    status.addError(Category.ENTITY_MISMATCH_STATE,
                            format(filesImporterMessagesBundle.getString(INCORRECT_ACT_POSITION_AMOUNT),
                                    messageDetails));
                }
            }
        }

        if (missingUom) {
            if (status == null) {
                status = buildEmpty(uploadAct).getImportStatusBuilder();
            }

            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.uomCode,
                    null,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }
    }

    private void processAct(UploadAct uploadAct, ModifyingAct modifyingAct) {
        TransshipmentActSaved saved = modifyingAct.getSavedAct();
        if (!saved.isImportFailed()) {
            for (ProcessingPosition p : modifyingAct.getProcessingPositions()) {
                TransshipmentActPositionDto position = p.modify();
                updateExistedPosition(position, saved.getTransshipmentAct(), p.getAmount());

                uploadAct.addUpdatedAct(p.getShipmentId(), saved.getTransshipmentAct());
            }

            TransshipmentActDto entity = modifyingAct.getSavedAct().getTransshipmentAct();

            BigDecimal amount = entity.getPositions()
                    .stream()
                    .filter(p -> !p.isDeleted())
                    .map(TransshipmentActPositionDto::getAmount)
                    .map(AmountDto::getValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            entity.setAmount(buildAmount(amount, entity.getAmount().getUom()));

            entity.getPositions()
                    .stream()
                    .filter(pos -> !pos.isDeleted())
                    .forEach(pos -> pos.setTankerloadPosition(modifyingAct.getTankerloadPosition()));

            entity.setDocumentValue(modifyingAct.getDocumentValue());

            if (!CollectionUtils.isEmpty(modifyingAct.getAdditionalDocuments())) {
                modifyingAct.getAdditionalDocuments()
                        .stream()
                        .map(AdditionalDocumentDto::getType)
                        .distinct()
                        .forEach(t -> entity.getAdditionalDocuments()
                                .removeIf(d -> Objects.equals(d.getType(), t)));

                entity.getAdditionalDocuments()
                        .addAll(modifyingAct.getAdditionalDocuments());
            }
        } else {
            //TODO: refactor
            saved.getPositions()
                    .stream()
                    .map(TransshipmentActPositionSaved::getShipment)
                    .filter(Objects::nonNull)
                    .map(ShipmentDto::getId)
                    .filter(Objects::nonNull)
                    .forEach(uploadAct::failed);

            uploadAct.getDtoIdsForAct(saved.getTransshipmentAct())
                    .forEach(uploadAct::failed);
        }
    }

    private void mergePosition(UploadAct uploadAct,
                               UploadActPosition uploadActPosition,
                               UploadActsDestinationPointValidator destinationPointValidator,
                               ShipmentsHandler shipmentsHandler,
                               Set<UUID> remainsFailedActs,
                               Map<ActKey, TransshipmentActSaved> createdActs,
                               Map<UUID, ModifyingAct> modifiedActs) {
        Iterator<ShipmentDto> shipmentIterator = uploadActPosition.getShipments().iterator();
        BigDecimal positionUploadAmount;

        if (uploadActPosition.isEnabledFullDrain() && uploadAct.getOperation() == Operation.RECEIPT) {
            positionUploadAmount = uploadActPosition.findNextStageAmount()
                    .orElse(uploadActPosition.getAmount());
        } else {
            positionUploadAmount = uploadActPosition.getAmount();
        }

        if (positionUploadAmount != null) {
            positionUploadAmount = positionUploadAmount.multiply(uploadActPosition.getConversionRate());
        }

        while (shipmentIterator.hasNext()) {
            ShipmentDto shipment = shipmentIterator.next();
            BigDecimal shipmentFreeVolume = shipmentsHandler.getFreeShipmentAmount(shipment, uploadAct.getOperation());

            if (shipmentFreeVolume != null && shipmentFreeVolume.signum() < 1) {
                continue;
            }

            if (positionUploadAmount != null && positionUploadAmount.signum() < 1) {
                break;
            }

            BigDecimal positionAmount;
            if (shipmentIterator.hasNext()
                    && (shipmentFreeVolume != null
                        && positionUploadAmount != null
                        && shipmentFreeVolume.compareTo(positionUploadAmount) < 0)) {
                positionAmount = shipmentFreeVolume;
            } else {
                if (uploadActPosition.getAmount() == null
                        && uploadAct.getOperation() == Operation.RECEIPT
                        && uploadActPosition.isEnabledFullDrain()) {
                    positionAmount = shipment.getWeight();
                } else {
                    positionAmount = positionUploadAmount;
                }
            }

            ProcessingPosition processingPosition = buildProcessingPosition(uploadAct,
                    uploadActPosition,
                    shipment,
                    positionAmount,
                    destinationPointValidator,
                    shipmentsHandler,
                    createdActs,
                    modifiedActs,
                    remainsFailedActs,
                    !shipmentIterator.hasNext(),
                    shipmentFreeVolume);

            if (processingPosition != null) {
                if (positionUploadAmount != null) {
                    positionUploadAmount = positionUploadAmount.subtract(processingPosition.getPositionAmount());
                }

                TransshipmentActDto updatedAct = processingPosition.getAct();

                shipmentsHandler.writeOffShipmentAmount(shipment,
                        updatedAct.getOperation(),
                        updatedAct,
                        processingPosition.getPosition(),
                        processingPosition.getPositionAmount());
            } else {
                if (positionUploadAmount != null) {
                    positionUploadAmount = positionUploadAmount.subtract(positionAmount);
                }
            }
        }
    }

    private ProcessingPosition buildProcessingPosition(UploadAct uploadAct,
                                                       UploadActPosition uploadActPosition,
                                                       ShipmentDto shipment,
                                                       BigDecimal positionAmount,
                                                       UploadActsDestinationPointValidator destinationPointValidator,
                                                       ShipmentsHandler shipmentsHandler,
                                                       Map<ActKey, TransshipmentActSaved> createdActs,
                                                       Map<UUID, ModifyingAct> modifiedActs,
                                                       Set<UUID> remainsFailedActs,
                                                       boolean lastShipment,
                                                       BigDecimal previousActsAmount) {
        if (shipment.getShipmentDate().isAfter(uploadAct.getDate())) {
            find(createdActs, ActKey.empty(), () -> buildEmpty(uploadAct))
                    .getImportStatusBuilder()
                    .addError(Category.ENTITY_MISMATCH_STATE,
                            Fields.waybillNumber,
                            shipment.getWaybillNumber(),
                            filesImporterMessagesBundle.getString(DATES_MISMATCHED));
            uploadAct.failed(uploadActPosition);
            return null;
        }

        final Operation operation = uploadAct.getOperation();

        if (operation == Operation.RECEIPT && uploadActPosition.isEnabledFullDrain() && positionAmount == null) {
            positionAmount = shipment.getWeight();
        }

        TransshipmentActSaved saved = transshipmentActBuilder.buildFull(uploadAct, destinationPointValidator);
        TransshipmentActDto entity = saved.getTransshipmentAct();
        UploadResult.Builder<TransshipmentActDto> status = saved.getImportStatusBuilder();

        ProcessingPosition processingPosition =
                createProcessingPosition(operation, uploadActPosition, shipment, status);
        final TransshipmentActPositionDto position = processingPosition.getPosition();

        processingPosition.setPositionAmount(positionAmount);
        processingPosition.setTonUom(uploadActPosition.getTonUom());
        processingPosition.setAct(entity);

        if (operation == Operation.DISPATCH) {
            RouteNodeDto transshipmentPoint = null;
            MaterialTechnicalResourceNodeDto previousActMaterial = null;

            //TODO: refactor
            if (uploadAct.isPreviousActsDataExists(shipment.getId())) {
                Optional<TransshipmentActDto> previous =
                        uploadAct.findPreviousAct(shipment.getId());
                if (previous.isPresent()) {
                    TransshipmentActDto previousAct = previous.get();
                    processingPosition.setPreviousAct(previousAct);

                    transshipmentPoint = transportHubService.findTransshipmentUnitFor(
                                    previousAct.getTransshipmentPoint(),
                                    uploadAct.getShipmentCondition().getCode(),
                                    OIL_PRODUCT)
                            .orElse(previousAct.getTransshipmentPoint());
                    previousActMaterial = previousAct.getMaterial();
                } else {
                    String message = format(filesImporterMessagesBundle.getString(RECEIPT_INCORRECT_PROCESSED),
                            formMessageDetails(uploadActPosition, shipment, false));
                    status.addError(Category.ENTITY_MISMATCH_STATE, "previousActNumber", null, message);
                    uploadAct.failed(uploadActPosition);
                }
            } else {
                LocalDate dateTill = Optionals.firstNonEmpty(
                        () -> Optional.ofNullable(uploadActPosition.getDrainTillDate()),
                        () -> Optional.ofNullable(uploadActPosition.getDrainActDate()))
                        .orElseGet(uploadAct::getDate);
                Collection<TransshipmentActDto> foundPreviousActs = findReceipts(shipment.getCode(),
                        uploadActPosition.getDrainShipmentCondition(),
                        dateTill);
                if (foundPreviousActs.size() == 1) {
                    TransshipmentActDto act = foundPreviousActs.iterator().next();
                    processingPosition.setPreviousAct(act);

                    transshipmentPoint = transportHubService.findTransshipmentUnitFor(
                                    act.getTransshipmentPoint(),
                                    uploadAct.getShipmentCondition().getCode(),
                                    OIL_PRODUCT)
                            .orElse(act.getTransshipmentPoint());
                    previousActMaterial = act.getMaterial();
                } else if (foundPreviousActs.size() > 1) {
                    String message = format(filesImporterMessagesBundle.getString(TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR),
                            uploadActPosition.getVehicleNumber(),
                            filesImporterMessagesBundle.getString(OF_RECEIPT));
                    status.addError(Category.ENTITY_MISMATCH_STATE,
                            Fields.vehicleNumber,
                            shipment.getVehicleNumber(),
                            message);
                    uploadAct.failed(uploadActPosition);
                } else {
                    String message = format(filesImporterMessagesBundle.getString(ARRIVAL_DATE_NOT_DETERMINED),
                            formMessageDetails(uploadActPosition, shipment, false));
                    status.addError(Category.ENTITY_MISMATCH_STATE, "previousActNumber", null, message);
                    uploadAct.failed(uploadActPosition);
                }
            }

            entity.setTransshipmentPoint(transshipmentPoint);
            entity.setMaterial(Optional.ofNullable(uploadActPosition.getLoadingMaterial())
                    .orElse(previousActMaterial));
        } else {
            if (!StringUtils.hasText(uploadAct.getNumber())
                    && uploadActPosition.isEnabledFullDrain()
                    && StringUtils.hasText(shipment.getWaybillNumber())) {
                entity.setNumber(shipment.getWaybillNumber().strip());
            }
            entity.setTransshipmentPoint(shipment.getDestinationStation());
            entity.setDestinationPoint(shipment.getDestinationStation());
            entity.setMaterial(shipment.getMaterialTechnicalResource());

            if (!StringUtils.hasText(entity.getNumber())) {
                status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                        Fields.drainActNumber,
                        null,
                        filesImporterMessagesBundle.getString(REQUIRED_FIELD));
                uploadAct.failed(uploadActPosition);
            }

            if (entity.getTransshipmentPoint() == null) {
                status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                        "transshipmentPoint",
                        null,
                        filesImporterMessagesBundle.getString(REQUIRED_FIELD));
                uploadAct.failed(uploadActPosition);
            }
        }

        final Collection<UploadResult.Message> messages = status.build().getMessages();
        saved = find(createdActs, entity);
        entity = saved.getTransshipmentAct();
        processingPosition.setAct(entity);
        status = saved.getImportStatusBuilder();
        status.addMessages(messages);

        if (status.hasErrors()) {
            saved = uploadAct.addSaved(saved);
            saved.addPosition(new TransshipmentActPositionSaved(position,
                    processingPosition.getCustomsCargoDeclaration(),
                    processingPosition.getContainerNumber(),
                    processingPosition.getPreviousAct(),
                    processingPosition.getPositionAmount()));
            uploadAct.failed(uploadActPosition);
            return null;
        }

        final boolean enabledUpdates = uploadAct.isEnabledActUpdates();

        Collection<TransshipmentActDto> foundExistedActs = findExistedActs(operation,
                operation == Operation.DISPATCH
                        ? entity.getShipmentCondition()
                        : null,
                operation == Operation.DISPATCH
                        ? entity.getActType()
                        : null,
                operation == Operation.DISPATCH
                        ? entity.getTransshipmentPoint()
                        : null,
                null,
                shipment.getCode(),
                operation == Operation.RECEIPT,
                operation == Operation.DISPATCH
                        ? entity.getVehicleNumber()
                        : null,
                operation == Operation.DISPATCH
                        ? entity.getDate()
                        : null,
                operation == Operation.DISPATCH
                        ? entity.getNumber()
                        : null);

        if (foundExistedActs.size() == 1) {
            TransshipmentActDto found = foundExistedActs.stream()
                    .findFirst()
                    .get();

            final boolean validActDate = isValidActDate(operation, found, entity, uploadActPosition);
            final boolean foundActTransshipmentPointIsInvalid = operation == Operation.RECEIPT
                    && entity.getTransshipmentPoint() != null
                    && transportHubService.findTransportRouteNodes(
                            List.of(found.getTransshipmentPoint().getId(),
                                    entity.getTransshipmentPoint().getId()))
                    .size() > 1;
            final boolean foundActApproved = found.getApprovalStatus() != null
                    && found.getApprovalStatus() == ApprovalStatus.APPROVED;

            if (foundActTransshipmentPointIsInvalid || !validActDate) {
                saved = uploadAct.addSaved(saved);
                status = saved.getImportStatusBuilder();
                status.addError(Category.ENTITY_MISMATCH_STATE,
                        Fields.drainActNumber,
                        entity.getNumber(),
                        format(filesImporterMessagesBundle.getString(SHIPMENT_ALREADY_RECEIVED),
                                uploadActPosition.getVehicleNumber(),
                                found.getNumber(),
                                dateFormatter.format(found.getDate())));
                saved.addPosition(new TransshipmentActPositionSaved(position,
                        processingPosition.getCustomsCargoDeclaration(),
                        processingPosition.getContainerNumber(),
                        processingPosition.getPreviousAct(),
                        processingPosition.getPositionAmount()));
                uploadAct.failed(uploadActPosition);
                return null;
            }

            saved = uploadAct.addSaved(new TransshipmentActSaved(found));
            entity = found;
            processingPosition.setAct(entity);
            saved.setAction(Action.UPDATE);
            saved.setExisted(true);
            status = saved.getImportStatusBuilder();

            if (foundActApproved && operation == Operation.DISPATCH) {
                String message = format(
                        filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                        found.getNumber(),
                        dateFormatter.format(found.getDate()),
                        found.getId());
                status.addError(Category.ENTITY_MISMATCH_STATE, "actNumber", found.getNumber(), message);
                uploadAct.failed(uploadActPosition);
                saved.addPosition(new TransshipmentActPositionSaved(position,
                        processingPosition.getCustomsCargoDeclaration(),
                        processingPosition.getContainerNumber(),
                        processingPosition.getPreviousAct(),
                        processingPosition.getPositionAmount()));
                return null;
            }

            final TransshipmentActSaved searchPositionSaved = saved;

            Optional<TransshipmentActPositionDto> foundPosition = found.getPositions()
                    .stream()
                    .filter(pos -> !pos.isDeleted())
                    .filter(pos -> pos.getShipment() != null
                            && pos.getInventoryPositionSurplus() == null)
                    .filter(pos -> Objects.equals(pos.getShipment().getId(), shipment.getId()))
                    .filter(pos -> Objects.equals(pos.getContainerNumber(),
                            processingPosition.getContainerNumber()))
                    .filter(pos -> !searchPositionSaved.isContainPosition(pos.getId()))
                    .findFirst();
            if (foundPosition.isPresent()) {
                TransshipmentActPositionDto fp = foundPosition.get();

                if (foundActApproved || !enabledUpdates) {
                    String message;

                    if (!enabledUpdates) {
                        message = filesImporterMessagesBundle.getString(TRANSSHIPMENT_ACTS_UPDATES_DISABLED);
                    } else {
                        String waybillNumber = requireNonNullElse(uploadActPosition.getWaybillNumber(), "");
                        String shipmentDate = requireNonNullElse(uploadActPosition.getShipmentDate(), "");

                        String messageDetails = format(
                                filesImporterMessagesBundle.getString("formattedShipmentShortData"),
                                waybillNumber,
                                shipmentDate);
                        message = format(filesImporterMessagesBundle.getString(PERIOD_CLOSED_FOR_CHANGES),
                                messageDetails);
                    }

                    if (isSamePositions(fp, processingPosition)) {
                        status.addInfo(message);
                        status.skip();
                        saved.setAction(null);
                        uploadAct.addFoundAct(shipment.getId(), found);
                    } else {
                        status.addError(Category.ENTITY_MISMATCH_STATE, "actNumber", found.getNumber(), message);
                        uploadAct.failed(uploadActPosition);
                    }

                    saved.addPosition(new TransshipmentActPositionSaved(position,
                            processingPosition.getCustomsCargoDeclaration(),
                            processingPosition.getContainerNumber(),
                            processingPosition.getPreviousAct(),
                            processingPosition.getPositionAmount()));
                    return null;
                } else {
                    processingPosition.setPosition(fp);
                    processingPosition.setExisted(true);
                    processingPosition.setTonUom(uploadActPosition.getTonUom());
                    processingPosition.setPositionAmount(positionAmount);

                    BigDecimal nextActsAmount = transshipmentActs.getNextStageAmounts(found.getId(), shipment.getId())
                            .getTotal();

                    if (nextActsAmount.compareTo(processingPosition.getPositionAmount()) > 0) {
                        if (remainsFailedActs.add(found.getId())) {
                            status.addError(Category.ENTITY_MISMATCH_STATE,
                                    "actAmount",
                                    found.getNumber(),
                                    filesImporterMessagesBundle.getString(NOT_ENOUGH_ACT_VOLUME));

                            uploadAct.getDtoIdsForAct(found)
                                    .forEach(uploadAct::failed);
                        }
                        uploadAct.failed(uploadActPosition);
                        saved.addPosition(new TransshipmentActPositionSaved(position,
                                processingPosition.getCustomsCargoDeclaration(),
                                processingPosition.getContainerNumber(),
                                processingPosition.getPreviousAct(),
                                processingPosition.getPositionAmount()));
                        return null;
                    }

                    String message =
                            filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
                    status.addInfo(
                            format(message, found.getNumber(), dateFormatter.format(found.getDate()), found.getId()));
                }
            } else if (foundActApproved) {
                String message = format(filesImporterMessagesBundle.getString(PERIOD_CLOSED_FOR_CHANGES),
                        formMessageDetails(uploadActPosition, shipment, true));

                status.addError(Category.ENTITY_MISMATCH_STATE,
                        "actNumber",
                        found.getNumber(),
                        format(filesImporterMessagesBundle.getString(PERIOD_CLOSED_FOR_CHANGES), message));
                uploadAct.failed(uploadActPosition);
                saved.addPosition(new TransshipmentActPositionSaved(position,
                        processingPosition.getCustomsCargoDeclaration(),
                        processingPosition.getContainerNumber(),
                        processingPosition.getPreviousAct(),
                        processingPosition.getPositionAmount()));
                return null;
            } else if (!enabledUpdates) {
                status.addError(Category.ENTITY_MISMATCH_STATE,
                        "actNumber",
                        found.getNumber(),
                        filesImporterMessagesBundle.getString(TRANSSHIPMENT_ACTS_UPDATES_DISABLED));
                uploadAct.failed(uploadActPosition);
                saved.addPosition(new TransshipmentActPositionSaved(position,
                        processingPosition.getCustomsCargoDeclaration(),
                        processingPosition.getContainerNumber(),
                        processingPosition.getPreviousAct(),
                        processingPosition.getPositionAmount()));
                return null;
            }
        } else if (foundExistedActs.size() > 1) {
            saved = uploadAct.addSaved(saved);
            status = saved.getImportStatusBuilder();
            String message = format(filesImporterMessagesBundle.getString(TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR),
                    uploadActPosition.getVehicleNumber(),
                    operation == Operation.DISPATCH
                            ? filesImporterMessagesBundle.getString(OF_DISPATCH)
                            : filesImporterMessagesBundle.getString(OF_RECEIPT));
            status.addError(Category.ENTITY_MISMATCH_STATE, Fields.vehicleNumber, shipment.getVehicleNumber(), message);
            uploadAct.failed(uploadActPosition);

            saved.addPosition(new TransshipmentActPositionSaved(position,
                    processingPosition.getCustomsCargoDeclaration(),
                    processingPosition.getContainerNumber(),
                    processingPosition.getPreviousAct(),
                    processingPosition.getPositionAmount()));
            return null;
        } else {
            saved = uploadAct.addSaved(saved);
            status = saved.getImportStatusBuilder();
        }

        if (operation == Operation.DISPATCH && processingPosition.getPreviousAct() != null) {
            TransshipmentActDto previous = processingPosition.getPreviousAct();

            if (previousActsAmount == null) {
                previousActsAmount = previous.getPositions()
                        .stream()
                        .filter(pos -> !pos.isDeleted())
                        .filter(pos -> pos.getShipment() != null
                                && pos.getInventoryPositionSurplus() == null)
                        .filter(pos -> Objects.equals(pos.getShipment().getId(), shipment.getId()))
                        .map(TransshipmentActPositionDto::getAmount)
                        .map(AmountDto::getValue)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                shipmentsHandler.setupAvailableShipmentAmount(shipment, operation, previousActsAmount);

                if (previousActsAmount.compareTo(processingPosition.getPositionAmount()) < 0) {
                    processingPosition.setPositionAmount(previousActsAmount);
                }
            }

            TransshipmentActNextStageAmount nextStageAmount =
                    transshipmentActs.getNextStageAmounts(previous.getId(), shipment.getId());
            BigDecimal nextActsAmount = nextStageAmount.getTotal()
                    .subtract(processingPosition.getPreviousPositionAmount())
                    .add(processingPosition.getPositionAmount());

            if (nextActsAmount.compareTo(previousActsAmount) > 0) {
                if (!lastShipment) {
                    BigDecimal amountExcess = nextStageAmount.getActVolume()
                            .subtract(previousActsAmount);
                    BigDecimal correctedPositionAmount = processingPosition.getPositionAmount()
                            .subtract(amountExcess);
                    processingPosition.setPositionAmount(correctedPositionAmount);
                } else {
                    if (remainsFailedActs.add(entity.getId())) {
                        String message = format(
                                filesImporterMessagesBundle.getString(AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED),
                                uploadActPosition.getVehicleNumber(),
                                formMessageDetails(uploadActPosition, shipment, true));

                        status.addError(Category.ENTITY_MISMATCH_STATE, "actAmount", entity.getNumber(), message);

                        uploadAct.getDtoIdsForAct(entity)
                                .forEach(uploadAct::failed);
                    }
                    uploadAct.failed(uploadActPosition);
                }
            }

            if (previous.getDate().isAfter(entity.getDate())) {
                String message = format(filesImporterMessagesBundle.getString(RECEIPT_DATE_IS_AFTER_DISPATCH_ACT),
                        dateFormatter.format(previous.getDate()),
                        shipment.getVehicleNumber(),
                        dateFormatter.format(entity.getDate()));
                status.addError(Category.ENTITY_MISMATCH_STATE,
                        "loadingActDate",
                        dateFormatter.format(entity.getDate()),
                        message);
                uploadAct.failed(uploadActPosition);
            }
        }

        processingPosition.addCargoManifestStampDates(uploadActPosition.getCargoManifestStampDates());
        processingPosition.addLoadingOrders(uploadActPosition.getLoadingOrders());
        saved.addPosition(new TransshipmentActPositionSaved(processingPosition.getPosition(),
                processingPosition.getCustomsCargoDeclaration(),
                processingPosition.getContainerNumber(),
                processingPosition.getPreviousAct(),
                processingPosition.getPositionAmount()));

        if (operation == Operation.RECEIPT) {
            if (shipmentsHandler.isProcessed(shipment, uploadAct.getOperation(), entity.getId())) {
                status.addError(Category.ENTITY_MISMATCH_STATE,
                        Fields.vehicleNumber,
                        shipment.getVehicleNumber(),
                        filesImporterMessagesBundle.getString(SPLIT_SHIPMENTS_IN_DIFFERENT_RECEIPTS));

                uploadAct.getDtoIdsForAct(entity)
                        .forEach(uploadAct::failed);
            }
        }

        final TransshipmentActSaved createModifyingActSaved = saved;
        ModifyingAct modifyingAct = modifiedActs.computeIfAbsent(entity.getId(),
                k -> new ModifyingAct(createModifyingActSaved));
        modifyingAct.addPosition(processingPosition);

        return processingPosition;
    }

    private void mergeAct(ModifyingAct modifyingAct, UploadAct uploadAct, String userName) {
        TransshipmentActSaved saved = modifyingAct.getSavedAct();
        TransshipmentActDto entity = saved.getTransshipmentAct();
        UploadResult.Builder<TransshipmentActDto> status = saved.getImportStatusBuilder();

        if (saved.isExisted() && isPartiallyUpload(modifyingAct)) {
            String message = filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
            status.addInfo(format(message, entity.getNumber(), dateFormatter.format(entity.getDate()), entity.getId()));
        } else {
            if (!saved.isExisted()) {
                entity.setApprovalStatus(ApprovalStatus.DRAFT);
                entity.setApprovalStatusTimestamp(Instant.now());

                modifyingAct.getProcessingPositions()
                        .forEach(p -> {
                            p.getPosition().setTransshipmentAct(entity);
                            entity.getPositions().add(p.getPosition());
                        });
            }

            fillTankerloadPosition(entity, modifyingAct, status, userName);
            fillDocumentValue(entity, uploadAct, modifyingAct, status);
            fillAdditionalDocuments(entity, modifyingAct);
        }
    }

    private boolean isPartiallyUpload(ModifyingAct modifyingAct) {
        Set<UUID> updatedPositions = modifyingAct.getProcessingPositions()
                .stream()
                .map(ProcessingPosition::getPosition)
                .map(TransshipmentActPositionDto::getId)
                .collect(Collectors.toSet());

        return modifyingAct.getSavedAct()
                .getTransshipmentAct()
                .getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .filter(p -> p.getShipment() != null && p.getInventoryPositionSurplus() == null)
                .anyMatch(p -> !updatedPositions.contains(p));
    }

    private ProcessingPosition createProcessingPosition(Operation operation,
                                                        UploadActPosition uploadActPosition,
                                                        ShipmentDto shipment,
                                                        UploadResult.Builder<TransshipmentActDto> status) {
        TransshipmentActPositionDto position = TransshipmentActPositionDto.builder()
                .shipment(shipment)
                .amount(buildAmount(BigDecimal.ZERO, uploadActPosition.getTonUom()))
                .build();

        ProcessingPosition processingPosition = new ProcessingPosition(shipment.getId());
        processingPosition.setPosition(position);
        processingPosition.setContainerNumber(uploadActPosition.getContainerNumber());

        fillCustomsCargoDeclaration(operation,
                processingPosition,
                uploadActPosition,
                position.getShipment(),
                status);

        return processingPosition;
    }

    private boolean isValidActDate(Operation operation,
                                   TransshipmentActDto found,
                                   TransshipmentActDto entity,
                                   UploadActPosition uploadActPosition) {
        if (operation == Operation.RECEIPT && uploadActPosition.getDrainTillDate() != null) {
            return !found.getDate().isAfter(uploadActPosition.getDrainTillDate());
        }
        return found.getDate().equals(entity.getDate());
    }

    private boolean isSamePositions(@NonNull TransshipmentActPositionDto source,
                                    @NonNull ProcessingPosition compared) {
        return Objects.equals(source.getShipment(), compared.getPosition().getShipment())
                && Objects.equals(source.getContainerNumber(), compared.getContainerNumber())
                && source.getInventoryPositionSurplus() == null
                && Objects.equals(source.getCustomsCargoDeclaration(), compared.getCustomsCargoDeclaration())
                && source.getAmount() != null
                && compared.getPosition().getAmount() != null
                && source.getAmount().getValue().compareTo(compared.getPositionAmount()) == 0
                && Objects.equals(source.getAmount().getUom(), compared.getPosition().getAmount().getUom());
    }

    /**
     * По умолчанию все объемы сохранены в тоннах.
     */
    private void updateExistedPosition(TransshipmentActPositionDto existedPosition,
                                       TransshipmentActDto existedAct,
                                       AmountDto newAmount) {
        AmountDto existedPositionAmount = existedPosition.getAmount();
        boolean amountChanged = existedPositionAmount.getValue().compareTo(newAmount.getValue()) != 0;

        existedPosition.setAmount(newAmount);
        if (amountChanged) {
            BigDecimal newActAmount = existedAct.getAmount()
                    .getValue()
                    .subtract(existedPositionAmount.getValue())
                    .add(newAmount.getValue());

            existedAct.setAmount(buildAmount(newActAmount, existedAct.getAmount().getUom()));
        }
    }

    private void fillTankerloadPosition(TransshipmentActDto entity,
                                        ModifyingAct modifyingAct,
                                        UploadResult.Builder<TransshipmentActDto> status,
                                        String username) {
        fillTankerloadPosition(entity, modifyingAct::setTankerloadPosition, status, username);
    }

    private void fillAdditionalDocuments(TransshipmentActDto entity, ModifyingAct modifyingAct) {
        if (entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())) {

            Collection<AdditionalDocumentDto> cargoManifestStampDates = modifyingAct.getProcessingPositions()
                    .stream()
                    .flatMap(p -> p.getCargoManifestStampDates().stream())
                    .distinct()
                    .map(actDataProvider::buildCargoManifestStampDate)
                    .collect(Collectors.toList());

            addAdditionalDocumentsToAct(modifyingAct.getAdditionalDocuments(),
                    CARGO_MANIFEST_STAMP_DATE,
                    cargoManifestStampDates);

            Collection<AdditionalDocumentDto> loadingOrders = modifyingAct.getProcessingPositions()
                    .stream()
                    .flatMap(p -> p.getLoadingOrders().stream())
                    .distinct()
                    .map(p -> actDataProvider.buildAdditionalDocument(LOADING_ORDER,
                            p.getFirst(),
                            p.getSecond(),
                            p.getSecond()))
                    .collect(Collectors.toList());

            addAdditionalDocumentsToAct(modifyingAct.getAdditionalDocuments(), LOADING_ORDER, loadingOrders);
        }
    }

    private void fillDocumentValue(TransshipmentActDto entity,
                                   UploadAct uploadAct,
                                   ModifyingAct modifyingAct,
                                   UploadResult.Builder<TransshipmentActDto> status) {
        if (entity.getOperation() == Operation.DISPATCH && uploadAct.getActAmountTotal() != null) {
            BigDecimal documentValue = uploadAct.getActAmountTotal();
            BigDecimal sum = modifyingAct.getProcessingPositions()
                    .stream()
                    .map(a -> a.positionAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (sum.compareTo(documentValue) < 0) {
                String messageDetails = format(filesImporterMessagesBundle.getString("formattedVolumeDetails"),
                        documentValue.subtract(sum),
                        entity.getNumber(),
                        dateFormatter.format(entity.getDate()));

                status.addWarning(format(filesImporterMessagesBundle.getString(FOUND_LEFTOVER), messageDetails));
            }
            modifyingAct.setDocumentValue(documentValue);
        }
    }

    private void fillCustomsCargoDeclaration(Operation operation,
                                             ProcessingPosition position,
                                             UploadActPosition uploadActPosition,
                                             ShipmentDto shipment,
                                             UploadResult.Builder<TransshipmentActDto> status) {
        String customsCargoDeclaration = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(uploadActPosition.getCustomsCargoDeclaration())
                        .filter(i -> operation == Operation.DISPATCH)
                        .map(String::strip)
                        .filter(StringUtils::hasText),
                () -> Optional.ofNullable(shipment.getCcd())
                        .filter(StringUtils::hasText))
                .orElse(null);
        if (operation == Operation.DISPATCH && !Objects.equals(shipment.getCcd(), customsCargoDeclaration)) {
            val shipmentData = format(filesImporterMessagesBundle.getString("formattedShipmentData"),
                    shipment.getVehicleNumber(),
                    shipment.getWaybillNumber(),
                    dateFormatter.format(shipment.getShipmentDate()));
            status.addWarning(
                    format(filesImporterMessagesBundle.getString(ACT_POSITION_CCD_MISMATCHED), shipmentData));
        }

        position.setCustomsCargoDeclaration(customsCargoDeclaration);
    }

    private ShipmentSearchCriteria buildShipmentSearchCriteria(UploadActPosition uploadActPosition) {
        boolean anyUpdatesEnabled = uploadActPosition.isEnabledDrainActUpdates()
                || uploadActPosition.isEnabledLoadingActUpdates();

        return ShipmentSearchCriteria.builder()
                .shippingDocumentNumber(uploadActPosition.getWaybillNumber())
                .vehicleNumber(uploadActPosition.getVehicleNumber())
                .shipmentConditionId(uploadActPosition.getShipmentCondition().getId())
                .shipmentDateTill(uploadActPosition.isShipmentDocumentRestricted()
                        ? null
                        : uploadActPosition.getShipmentDateTill())
                .customsCargoDeclaration(uploadActPosition.isShipmentDocumentRestricted()
                        ? null
                        : uploadActPosition.getCustomsCargoDeclaration())
                .drainVolumeExist(anyUpdatesEnabled
                        ? null
                        : true)
                .drainDateTill(anyUpdatesEnabled
                        ? null
                        : uploadActPosition.getShipmentDateTill())
                .onlyActive(true)
                .build();
    }

    private List<ShipmentDto> findShipments(ShipmentSearchCriteria searchCriteria) {
        return shipmentService.find(searchCriteria);
    }

    private void sortShipments(List<ShipmentDto> shipments) {
        shipments.sort(Comparator.comparing(ShipmentDto::getShipmentDate, nullsLast(naturalOrder()))
                .thenComparing(ShipmentDto::getWaybillNumber, nullsLast(naturalOrder()))
                .thenComparing(ShipmentDto::getVehicleNumber, nullsLast(naturalOrder()))
                .thenComparing(s -> s.getMaterialTechnicalResource().getId())
                .thenComparing(ShipmentDto::getWeight, nullsLast(naturalOrder())));
    }

    private TransshipmentActSaved find(Map<ActKey, TransshipmentActSaved> acts,
                                       ActKey key,
                                       Supplier<TransshipmentActSaved> actSupplier) {
        return acts.computeIfAbsent(key, k -> actSupplier.get());
    }

    private TransshipmentActSaved find(Map<ActKey, TransshipmentActSaved> acts,
                                       TransshipmentActDto act) {
        ActKey key = new ActKey(act.getNumber(),
                act.getTransshipmentPoint(),
                act.getDestinationPoint(),
                act.getMaterial());
        Supplier<TransshipmentActSaved> actSupplier = () -> {
            TransshipmentActSaved saved = new TransshipmentActSaved(act);
            saved.setAction(Action.CREATE);
            return saved;
        };
        return find(acts, key, actSupplier);
    }

    private Collection<TransshipmentActDto> findReceipts(String shipmentCode,
                                                         ShipmentConditionDto shipmentCondition,
                                                         LocalDate dateTill) {
        return findExistedActs(Operation.RECEIPT,
                shipmentCondition,
                null,
                null,
                dateTill,
                shipmentCode,
                true,
                null,
                null,
                null);
    }

    /**
     * Метод проверяет подходит ли создаваемый акт под разрешения инспектора.
     */
    private boolean checkActMatchForPermissions(ModifyingAct act, String userCompanyId) {
        Set<UUID> producersId = new HashSet<>();
        Set<UUID> shipmentsId = new HashSet<>();
        TransshipmentActDto entity = act.getSavedAct().getTransshipmentAct();

        Stream.concat(entity.getPositions()
                            .stream()
                            .filter(p -> !p.isDeleted()),
                    act.getProcessingPositions()
                            .stream()
                            .map(ProcessingPosition::getPosition))
                .map(TransshipmentActPositionDto::getShipment)
                .filter(Objects::nonNull)
                .forEach(s -> {
                    shipmentsId.add(s.getId());
                    producersId.add(s.getRefinery().getId());
                });

        return inspectorPermissionsService.isActMatchForPermissions(
                extractField(entity.getDestinationPoint(), RouteNodeDto::getId),
                entity.getDate(),
                extractField(entity.getMaterial(), MaterialTechnicalResourceNodeDto::getId),
                entity.getCargoType(),
                new ArrayList<>(producersId),
                new ArrayList<>(shipmentsId),
                userCompanyId);
    }

    private String formMessageDetails(UploadActPosition uploadActPosition,
                                      ShipmentDto shipment,
                                      boolean shortMessage) {
        String dtoWaybillNumber = uploadActPosition.getWaybillNumber();
        String dtoShipmentDate = uploadActPosition.getShipmentDate();

        String waybillNumber = !isBlank(dtoWaybillNumber)
                ? dtoWaybillNumber
                : shipment.getWaybillNumber();
        String shipmentDate = !isBlank(dtoShipmentDate)
                ? dtoShipmentDate
                : String.valueOf(shipment.getShipmentDate());

        if (!shortMessage) {
            String dtoVehicleNumber = uploadActPosition.getVehicleNumber();

            String vehicleNumber = !isBlank(dtoVehicleNumber)
                    ? dtoVehicleNumber
                    : String.valueOf(shipment.getVehicleNumber());

            String shipmentData = format(filesImporterMessagesBundle.getString("formattedShipmentData"),
                    vehicleNumber, waybillNumber, shipmentDate);

            String lineNumber = format(filesImporterMessagesBundle.getString("lineNumber"),
                    uploadActPosition.getLineNumbers());

            return String.join(", ", shipmentData, lineNumber);
        }

        return format(filesImporterMessagesBundle.getString("formattedShipmentShortData"),
                waybillNumber, shipmentDate);
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    private static class ProcessingPosition {
        @Getter
        @EqualsAndHashCode.Include
        final UUID shipmentId;
        @Getter
        final Set<LocalDate> cargoManifestStampDates = new HashSet<>();
        @Getter
        final Set<Pair<String, LocalDate>> loadingOrders = new HashSet<>();
        @Getter(AccessLevel.PRIVATE)
        @EqualsAndHashCode.Include
        TransshipmentActPositionDto position;
        @Getter
        @Setter
        BigDecimal positionAmount;
        @Getter
        BigDecimal previousPositionAmount;
        @Getter
        @Setter
        UomDto tonUom;
        @Setter
        @Getter
        boolean existed;
        @Setter
        @Getter
        String customsCargoDeclaration;
        @Setter
        @Getter
        String containerNumber;
        @Getter
        @Setter
        TransshipmentActDto previousAct;
        @Getter
        @Setter
        TransshipmentActDto act;

        void setPosition(TransshipmentActPositionDto position) {
            this.position = position;
            if (position != null && position.getAmount() != null && position.getAmount().getValue() != null) {
                previousPositionAmount = position.getAmount().getValue();
            } else {
                previousPositionAmount = BigDecimal.ZERO;
            }
        }

        void addCargoManifestStampDates(Collection<LocalDate> cargoManifestStampDates) {
            if (!CollectionUtils.isEmpty(cargoManifestStampDates)) {
                this.cargoManifestStampDates.addAll(cargoManifestStampDates);
            }
        }

        void addLoadingOrders(Collection<Pair<String, LocalDate>> loadingOrders) {
            if (!CollectionUtils.isEmpty(loadingOrders)) {
                this.loadingOrders.addAll(loadingOrders);
            }
        }

        TransshipmentActPositionDto modify() {
            position.setCustomsCargoDeclaration(customsCargoDeclaration);
            position.setContainerNumber(containerNumber);
            position.setPreviousTransshipmentAct(previousAct);

            return position;
        }

        AmountDto getAmount() {
            return AmountDto.builder()
                    .value(positionAmount)
                    .uom(tonUom)
                    .build();
        }
    }

    @Data
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    private static class ModifyingAct {
        TransshipmentActSaved savedAct;
        Collection<ProcessingPosition> processingPositions;
        TankerloadPositionDto tankerloadPosition;
        BigDecimal documentValue;
        Set<AdditionalDocumentDto> additionalDocuments = new HashSet<>();

        ModifyingAct(TransshipmentActSaved savedAct) {
            this(savedAct, new ArrayList<>());
        }

        ModifyingAct(TransshipmentActSaved savedAct, Collection<ProcessingPosition> processingPositions) {
            this.savedAct = savedAct;
            this.processingPositions = processingPositions;
        }

        void addPosition(ProcessingPosition position) {
            processingPositions.add(position);
        }
    }

    @Value
    private static class ActKey {
        String number;
        RouteNodeDto transshipmentPoint;
        RouteNodeDto destinationPoint;
        MaterialTechnicalResourceNodeDto material;

        static ActKey empty() {
            return new ActKey(null, null, null, null);
        }
    }
}
