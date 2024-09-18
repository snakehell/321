package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubs;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.Action;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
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
import java.util.ArrayList;
import java.util.Collection;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE;
import static com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType.LOADING_ORDER;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isBlank;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ARRIVAL_DATE_NOT_DETERMINED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.DATES_MISMATCHED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.DUPLICATES_FOUND;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.FOUND_LEFTOVER;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NOT_ENOUGH_ACT_VOLUME;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NO_NOMINATION_FOR_CARGO_INSPECTION;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.OF_DISPATCH;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.OF_RECEIPT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.PERIOD_CLOSED_FOR_CHANGES;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.RECEIPT_DATE_IS_AFTER_DISPATCH_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPMENT_ALREADY_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SPLIT_SHIPMENTS_IN_DIFFERENT_RECEIPTS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.THERE_IS_NO_NOMINATION_FOR_TANKER;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TRANSSHIPMENT_ACTS_UPDATES_DISABLED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT;
import static java.text.MessageFormat.format;
import static java.util.stream.Collectors.groupingBy;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActPositionsMerging implements TransshipmentActDataMerging {
    //TODO: move to web
    ResourceBundle filesImporterMessagesBundle;
    TransshipmentActs transshipmentActs;
    TransshipmentActService transshipmentActService;
    TankerloadService tankerloadService;
    TransportHubs transportHubs;
    TransshipmentActBuilder transshipmentActBuilder;
    InspectorPermissionsService inspectorPermissionsService;

    @Override
    public void merge(UploadAct uploadAct,
                      List<PreprocessedPositionWrapper> preprocessedPositions,
                      String userCompanyId,
                      String userName) {
        Set<UUID> remainsFailedActs = new HashSet<>();
        Map<UUID, TransshipmentActDto> updatedActs = new HashMap<>();
        Status.Builder<TransshipmentActDto> status = Status.builder();
        Set<TransshipmentActData> duplicates = new HashSet<>();

        uploadAct.getTransshipmentActData()
                .stream()
                .peek(a -> markDuplicate(uploadAct, duplicates, a, remainsFailedActs))
                .collect(groupingBy(p -> UploadActPart.build(p, uploadAct.getOperation())))
                .entrySet()
                .stream()
                .map(e -> mergeAct(
                        uploadAct, e.getKey(), e.getValue(), remainsFailedActs, updatedActs, userCompanyId, userName))
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .forEach(a -> processAct(uploadAct, a, remainsFailedActs, updatedActs));

        if (!remainsFailedActs.isEmpty()) {
            uploadAct.allFailed();
            status.addValidationError("uploadAct", "failed");
        }
        uploadAct.setImportStatus(status.build());
    }

    private boolean markDuplicate(UploadAct uploadAct,
                                  Set<TransshipmentActData> duplicates,
                                  TransshipmentActData act,
                                  Set<UUID> remainsFailedActs) {
        val dto = act.getDto();

        boolean isDuplicateExist = duplicates.stream()
                .map(TransshipmentActData::getDto)
                .anyMatch(d -> d.isDuplicate(dto));

        if (isDuplicateExist) {
            act.setDuplicate(true);
            uploadAct.failed(act.getDto().getId());
            remainsFailedActs.add(act.getDto().getId());
            return true;
        } else {
            duplicates.add(act);
            return false;
        }
    }

    private void processAct(UploadAct uploadAct,
                            ModifyingAct modifyingAct,
                            Set<UUID> remainsFailedActs,
                            Map<UUID, TransshipmentActDto> updatedActs) {
        if (CollectionUtils.isEmpty(remainsFailedActs)) {
            TransshipmentActSaved saved = modifyingAct.getSavedAct();
            if (!saved.isImportFailed()) {
                for (ProcessingPosition p : modifyingAct.getProcessingPositions()) {
                    TransshipmentActPositionDto position = p.modify();
                    updateExistedPosition(position, saved.getTransshipmentAct(), p.getAmount());

                    updatedActs.entrySet()
                            .stream()
                            .filter(e -> Objects.equals(e.getValue().getId(),
                                    saved.getTransshipmentAct().getId()))
                            .forEach(e -> uploadAct.addUpdatedAct(e.getKey(), saved.getTransshipmentAct()));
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
                    Set<AdditionalDocumentType> updatedTypes = modifyingAct.getAdditionalDocuments()
                            .stream()
                            .map(AdditionalDocumentDto::getType)
                            .collect(Collectors.toSet());
                    entity.getAdditionalDocuments()
                            .removeIf(d -> updatedTypes.contains(d.getType()));

                    entity.getAdditionalDocuments()
                            .addAll(modifyingAct.getAdditionalDocuments());
                }
            } else {
                uploadAct.getDtoIdsForAct(saved.getTransshipmentAct())
                        .forEach(uploadAct::failed);
            }
        }
    }

    private Collection<ModifyingAct> mergeAct(UploadAct uploadAct,
                                              UploadActPart uploadActPart,
                                              List<TransshipmentActData> uploadActPositions,
                                              Set<UUID> remainsFailedActs,
                                              Map<UUID, TransshipmentActDto> updatedActs,
                                              String userCompanyId,
                                              String userName) {
        TransshipmentActData transshipmentActData = uploadActPositions.stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));

        TransshipmentActSaved saved =
                transshipmentActBuilder.merge(uploadAct, transshipmentActData, uploadActPositions);
        saved.setAction(Action.CREATE);
        TransshipmentActDto entity = saved.getTransshipmentAct();
        Status.Builder<TransshipmentActDto> status = saved.getImportStatusBuilder();

        if (transshipmentActData.isDuplicate()) {
            String waybillNumber = extractField(transshipmentActData.getDto(),
                    TransshipmentActUploadDto::getWaybillNumber) != null
                    ? extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getWaybillNumber)
                    : "";
            String shipmentDate = extractField(transshipmentActData.getDto(),
                    TransshipmentActUploadDto::getShipmentDate) != null
                    ? extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getShipmentDate)
                    : "";

            String message = format(filesImporterMessagesBundle.getString("formattedShipmentDataWithString"),
                    extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getLineNumber),
                    waybillNumber, shipmentDate);

            status.addValidationError(Status.Message.Scope.GLOBAL,
                    format(filesImporterMessagesBundle.getString(DUPLICATES_FOUND), message));
            uploadAct.addSaved(saved);
            saved.addPosition(TransshipmentActPositionSaved.empty());
            return null;
        }

        if (status.hasErrors()) {
            uploadAct.addSaved(saved);
            saved.addPosition(TransshipmentActPositionSaved.empty());
            uploadActPositions.forEach(p -> uploadAct.failed(p.getDto().getId()));
            return null;
        }

        final UomDto uom = transshipmentActData.getUom(uploadAct.getOperation());
        final UomDto tonUom = transshipmentActData.getTonUom();
        final ShipmentConditionDto shipmentCondition = transshipmentActData.getShipmentCondition();
        final BigDecimal conversionRate = UomUtils.getConversionRate(uom.getCode(), tonUom.getCode());
        //TODO: refactor
        final ShipmentConditionDto drainShipmentConditionFilter =
                Optional.ofNullable(transshipmentActData.getActShipmentCondition(Operation.RECEIPT))
                        .map(TransshipmentActData.EntityField::getValue)
                        .orElse(shipmentCondition);

        Map<UUID, TransshipmentActDto> existedActs = new HashMap<>();
        Map<UUID, ModifyingAct> modifiedActs = new HashMap<>();

        boolean actMatchForPermissions = checkActMatchForPermissions(
                entity,
                uploadActPositions,
                uploadAct,
                drainShipmentConditionFilter,
                transshipmentActData,
                userCompanyId);

        if (!actMatchForPermissions) {
            status.addValidationError(Status.Message.Scope.GLOBAL,
                    format(filesImporterMessagesBundle.getString(NO_NOMINATION_FOR_CARGO_INSPECTION),
                            userName));
            uploadAct.markedInspectorPermissionViolation();
            uploadAct.addSaved(saved);
            saved.addPosition(TransshipmentActPositionSaved.empty());
            return null;
        }

        Collection<ProcessingPosition> processingPositions = buildProcessingPositions(saved,
                uploadAct,
                uploadActPart,
                uploadActPositions,
                existedActs,
                updatedActs,
                modifiedActs,
                remainsFailedActs,
                tonUom,
                conversionRate,
                drainShipmentConditionFilter);

        if (entity.getMaterial() == null) {
            TransshipmentActData.EntityField<MaterialTechnicalResourceNodeDto> material =
                    transshipmentActData.getActMaterial(entity.getOperation());
            if (material.isEmpty()) {
                status.addValidationError(material.getFieldName(),
                        filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            } else {
                entity.setMaterial(material.getValue());
            }
        }

        if (status.hasErrors()) {
            uploadAct.addSaved(saved);
            if (saved.getPositions().isEmpty()) {
                saved.addPosition(TransshipmentActPositionSaved.empty());
            }
            return null;
        }

        boolean updateExistedAct = existedActs.values().size() == 1;

        Collection<ProcessingPosition> positions = processingPositions.stream()
                .filter(p -> updateExistedAct || !p.isExisted())
                .collect(Collectors.toCollection(ArrayList::new));

        if (!positions.isEmpty()) {
            BigDecimal amount = positions
                    .stream()
                    .map(ProcessingPosition::getPreviousPositionAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            entity.setAmount(buildAmount(amount, tonUom));
            entity.setApprovalStatus(ApprovalStatus.DRAFT);
            entity.setApprovalStatusTimestamp(Instant.now());

            checkExistedAct(existedActs.values(), entity, status, saved);

            positions.forEach(p -> {
                p.getPosition().setTransshipmentAct(entity);
                entity.getPositions().add(p.getPosition());
            });

            ModifyingAct modifyingAct = new ModifyingAct(saved, processingPositions);

            fillTankerloadPosition(entity, modifyingAct, status, userName);
            fillDocumentValue(entity, transshipmentActData.getDto(), conversionRate, modifyingAct, status);
            fillAdditionalDocuments(entity, processingPositions, modifyingAct);

            processingPositions.stream()
                    .filter(p -> updateExistedAct || !p.isExisted())
                    .forEach(d -> updatedActs.put(d.getDtoId(), entity));

            uploadAct.addSaved(saved);
            List<ModifyingAct> modifyingActs = new ArrayList<>(modifiedActs.values());
            modifyingActs.add(modifyingAct);
            return modifyingActs;
        } else {
            return modifiedActs.values();
        }
    }

    private Collection<ProcessingPosition> buildProcessingPositions(TransshipmentActSaved saved,
                                                                    UploadAct uploadAct,
                                                                    UploadActPart uploadActPart,
                                                                    List<TransshipmentActData> uploadActPositions,
                                                                    Map<UUID, TransshipmentActDto> existedActs,
                                                                    Map<UUID, TransshipmentActDto> updatedActs,
                                                                    Map<UUID, ModifyingAct> modifiedActs,
                                                                    Set<UUID> remainsFailedActs,
                                                                    UomDto tonUom,
                                                                    BigDecimal conversionRate,
                                                                    ShipmentConditionDto drainShipmentConditionFilter) {
        final Collection<UniqueShipmentData> allShipmentsData = uploadActPositions.stream()
                .filter(pos -> pos.getShipment() != null)
                .map(pos -> new UniqueShipmentData(pos.getShipment(),
                        getContainerNumber(uploadAct.getOperation(), pos.getDto())))
                .collect(Collectors.toSet());

        return uploadActPositions.stream()
                .flatMap(p -> buildProcessingPositions(saved,
                                uploadAct,
                                uploadActPart,
                                p,
                                allShipmentsData,
                                existedActs,
                                updatedActs,
                                modifiedActs,
                                remainsFailedActs,
                                tonUom,
                                conversionRate,
                                drainShipmentConditionFilter))
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private Stream<ProcessingPosition> buildProcessingPositions(TransshipmentActSaved saved,
                                                                UploadAct uploadAct,
                                                                UploadActPart uploadActPart,
                                                                TransshipmentActData transshipmentActData,
                                                                Collection<UniqueShipmentData> allShipmentsData,
                                                                Map<UUID, TransshipmentActDto> existedActs,
                                                                Map<UUID, TransshipmentActDto> updatedActs,
                                                                Map<UUID, ModifyingAct> modifiedActs,
                                                                Set<UUID> remainsFailedActs,
                                                                UomDto tonUom,
                                                                BigDecimal conversionRate,
                                                                ShipmentConditionDto drainShipmentConditionFilter) {
        val positionAmountField = transshipmentActData.getActPositionAmount(uploadAct.getOperation());
        if (positionAmountField.isEmpty()) {
            saved.getImportStatusBuilder()
                    .addValidationError(positionAmountField.getFieldName(),
                            filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            uploadAct.failed(transshipmentActData.getDto().getId());

            ProcessingPosition processingPosition = createProcessingPosition(uploadAct.getOperation(),
                    transshipmentActData,
                    transshipmentActData.getShipment(),
                    tonUom);

            saved.addPosition(new TransshipmentActPositionSaved(processingPosition.getPosition(),
                    processingPosition.getCustomsCargoDeclaration(),
                    processingPosition.getContainerNumber(),
                    null,
                    processingPosition.getPositionAmount()));
            return Stream.empty();
        }

        BigDecimal positionUploadAmount = positionAmountField.getValue().multiply(conversionRate);
        List<ProcessingPosition> positions = new ArrayList<>();
        Iterator<ShipmentDto> shipmentIterator = transshipmentActData.getShipments().iterator();

        while (shipmentIterator.hasNext()) {
            ShipmentDto shipment = shipmentIterator.next();
            BigDecimal shipmentFreeVolume = uploadAct.getFreeVolume(shipment);
            UniqueShipmentData shipmentData =  new UniqueShipmentData(
                    shipment, getContainerNumber(uploadAct.getOperation(), transshipmentActData.getDto()));

            if ((shipmentFreeVolume != null && shipmentFreeVolume.signum() < 1) || positionUploadAmount.signum() < 1) {
                //TODO: refactor
                if (uploadAct.getOperation() == Operation.RECEIPT) {
                    uploadAct.addMapping(
                            transshipmentActData.getDto().getId(), uploadActPart.getLastActMapping(shipmentData));
                }

                continue;
            }

            BigDecimal positionAmount;
            if (shipmentIterator.hasNext()
                    && (shipmentFreeVolume != null && shipmentFreeVolume.compareTo(positionUploadAmount) < 0)) {
                positionAmount = shipmentFreeVolume;
            } else {
                positionAmount = positionUploadAmount;
            }

            ProcessingPosition processingPosition = buildProcessingPosition(saved,
                    shipment,
                    uploadAct,
                    transshipmentActData,
                    positionAmount,
                    allShipmentsData,
                    existedActs,
                    updatedActs,
                    modifiedActs,
                    remainsFailedActs,
                    tonUom,
                    drainShipmentConditionFilter,
                    !shipmentIterator.hasNext(),
                    shipmentFreeVolume);
            if (processingPosition != null) {
                positions.add(processingPosition);

                positionUploadAmount = positionUploadAmount.subtract(processingPosition.getPositionAmount());

                TransshipmentActDto updatedAct = processingPosition.getPosition().getTransshipmentAct() == null
                        ? saved.getTransshipmentAct()
                        : processingPosition.getPosition().getTransshipmentAct();
                uploadAct.writeOffShipmentAmount(
                        shipment, updatedAct, processingPosition.getPosition(), processingPosition.getPositionAmount());
                uploadActPart.addActMapping(shipmentData, updatedAct);
            }
        }

        return positions.stream();
    }

    private ProcessingPosition buildProcessingPosition(TransshipmentActSaved saved,
                                                       ShipmentDto shipment,
                                                       UploadAct uploadAct,
                                                       TransshipmentActData transshipmentActData,
                                                       BigDecimal positionAmount,
                                                       Collection<UniqueShipmentData> allShipmentsData,
                                                       Map<UUID, TransshipmentActDto> existedActs,
                                                       Map<UUID, TransshipmentActDto> updatedActs,
                                                       Map<UUID, ModifyingAct> modifiedActs,
                                                       Set<UUID> remainsFailedActs,
                                                       UomDto tonUom,
                                                       ShipmentConditionDto drainShipmentConditionFilter,
                                                       boolean lastShipment,
                                                       BigDecimal previousActsAmount) {
        TransshipmentActDto entity = saved.getTransshipmentAct();
        Status.Builder<TransshipmentActDto> status = saved.getImportStatusBuilder();

        if (shipment.getShipmentDate().isAfter(entity.getDate())) {
            status.addValidationError(Fields.waybillNumber,
                    filesImporterMessagesBundle.getString(DATES_MISMATCHED));
            uploadAct.failed(transshipmentActData.getDto().getId());
            saved.addPosition(TransshipmentActPositionSaved.empty());
            return null;
        }

        final Operation operation = uploadAct.getOperation();
        ProcessingPosition processingPosition =
                createProcessingPosition(operation, transshipmentActData, shipment, tonUom);
        TransshipmentActPositionDto position = processingPosition.getPosition();

        processingPosition.setPositionAmount(positionAmount);
        processingPosition.setTonUom(tonUom);

        final boolean enabledUpdates = transshipmentActData.isEnabledUpdates(operation);

        Collection<TransshipmentActDto> foundExistedActs = findExistedActs(entity.getOperation(),
                shipment.getCode(),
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

            saved = uploadAct.addSaved(new TransshipmentActSaved(found));
            saved.setAction(Action.UPDATE);
            status = saved.getImportStatusBuilder();

            final Collection<UniqueShipmentData> existedActShipments = found.getPositions()
                    .stream()
                    .filter(pos -> !pos.isDeleted())
                    .map(pos -> {
                        ShipmentDto sh = pos.getInventoryPositionSurplus() != null
                                ? null
                                : pos.getShipment();
                        return new UniqueShipmentData(sh, pos.getContainerNumber());
                    })
                    .collect(Collectors.toSet());

            boolean validActDate = isValidActDate(operation, found, entity, transshipmentActData);

            boolean sameAct = existedActShipments.size() == allShipmentsData.size()
                    && existedActShipments.containsAll(allShipmentsData)
                    && validActDate;

            if (sameAct) {
                existedActs.put(found.getId(), found);
            }

            boolean foundActApproved = found.getApprovalStatus() != null
                    && found.getApprovalStatus() == ApprovalStatus.APPROVED;

            boolean foundActTransshipmentPointIsInvalid = operation == Operation.RECEIPT
                    && entity.getTransshipmentPoint() != null
                    && transportHubs.findTransportRouteNodes(
                            List.of(found.getTransshipmentPoint().getId(),
                                    entity.getTransshipmentPoint().getId()))
                    .size() > 1;

            if (foundActTransshipmentPointIsInvalid || !validActDate) {
                status.addValidationError(Fields.drainActNumber,
                        format(filesImporterMessagesBundle.getString(SHIPMENT_ALREADY_RECEIVED),
                                transshipmentActData.getDto().getVehicleNumber(),
                                found.getNumber(),
                                found.getDate()));
                uploadAct.failed(transshipmentActData.getDto().getId());
                saved.addPosition(new TransshipmentActPositionSaved(position,
                        processingPosition.getCustomsCargoDeclaration(),
                        processingPosition.getContainerNumber(),
                        null,
                        processingPosition.getPositionAmount()));
                return null;
            } else if (foundActApproved && operation == Operation.DISPATCH) {
                status.addValidationError("actNumber",
                        format(filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                                found.getNumber(),
                                found.getDate(),
                                found.getId()));
                uploadAct.failed(transshipmentActData.getDto().getId());
                saved.addPosition(new TransshipmentActPositionSaved(position,
                        processingPosition.getCustomsCargoDeclaration(),
                        processingPosition.getContainerNumber(),
                        null,
                        processingPosition.getPositionAmount()));
                return null;
            } else {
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
                            String waybillNumber = extractField(transshipmentActData.getDto(),
                                    TransshipmentActUploadDto::getWaybillNumber) != null
                                    ? extractField(transshipmentActData.getDto(),
                                    TransshipmentActUploadDto::getWaybillNumber)
                                    : "";
                            String shipmentDate = extractField(transshipmentActData.getDto(),
                                    TransshipmentActUploadDto::getShipmentDate) != null
                                    ? extractField(transshipmentActData.getDto(),
                                    TransshipmentActUploadDto::getShipmentDate)
                                    : "";

                            String messageDetails = format(
                                    filesImporterMessagesBundle.getString("formattedShipmentShortData"),
                                    waybillNumber, shipmentDate);
                            message = format(
                                    filesImporterMessagesBundle.getString(PERIOD_CLOSED_FOR_CHANGES),
                                    messageDetails);
                        }

                        if (isSamePositions(fp, processingPosition)) {
                            status.addInfo(message);
                            saved.setAction(null);
                        } else {
                            status.addValidationError("actNumber", message);
                            uploadAct.failed(transshipmentActData.getDto().getId());
                        }
                        uploadAct.addFoundAct(transshipmentActData.getDto().getId(), found);

                        saved.addPosition(new TransshipmentActPositionSaved(position,
                                processingPosition.getCustomsCargoDeclaration(),
                                processingPosition.getContainerNumber(),
                                null,
                                processingPosition.getPositionAmount()));
                        return null;
                    } else {
                        processingPosition.setPosition(fp);
                        processingPosition.setExisted(true);
                        processingPosition.setTonUom(tonUom);
                        processingPosition.setPositionAmount(positionAmount);

                        BigDecimal nextActsAmount = transshipmentActs.getNextActsAmount(
                                found.getId(), shipment.getId());

                        if (nextActsAmount.compareTo(processingPosition.getPositionAmount()) > 0) {
                            if (remainsFailedActs.add(found.getId())) {
                                status.addValidationError("actAmount",
                                        filesImporterMessagesBundle.getString(NOT_ENOUGH_ACT_VOLUME));

                                uploadAct.getDtoIdsForAct(found)
                                        .forEach(uploadAct::failed);
                            }
                            uploadAct.failed(transshipmentActData.getDto().getId());
                            saved.addPosition(new TransshipmentActPositionSaved(position,
                                    processingPosition.getCustomsCargoDeclaration(),
                                    processingPosition.getContainerNumber(),
                                    null,
                                    processingPosition.getPositionAmount()));
                            return null;
                        } else {
                            updatedActs.put(transshipmentActData.getDto().getId(), found);

                            final TransshipmentActSaved createModifyingActSaved = saved;
                            ModifyingAct modifyingAct =
                                    modifiedActs.computeIfAbsent(found.getId(),
                                            k -> new ModifyingAct(createModifyingActSaved));
                            modifyingAct.addPosition(processingPosition);

                            String message =
                                    filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
                            status.addInfo(
                                    format(message, found.getNumber(), found.getDate(), found.getId()));
                        }
                    }
                } else if (foundActApproved) {
                    String messageDetails = formMessageDetails(transshipmentActData, shipment, true);
                    status.addValidationError("actNumber", format(
                            filesImporterMessagesBundle.getString(PERIOD_CLOSED_FOR_CHANGES), messageDetails));
                    uploadAct.failed(transshipmentActData.getDto().getId());
                    saved.addPosition(new TransshipmentActPositionSaved(position,
                            processingPosition.getCustomsCargoDeclaration(),
                            processingPosition.getContainerNumber(),
                            null,
                            processingPosition.getPositionAmount()));
                    return null;
                } else if (!enabledUpdates) {
                    status.addValidationError("actNumber",
                            filesImporterMessagesBundle.getString(TRANSSHIPMENT_ACTS_UPDATES_DISABLED));
                    uploadAct.failed(transshipmentActData.getDto().getId());
                    saved.addPosition(new TransshipmentActPositionSaved(position,
                            processingPosition.getCustomsCargoDeclaration(),
                            processingPosition.getContainerNumber(),
                            null,
                            processingPosition.getPositionAmount()));
                    return null;
                }
            }
        } else if (foundExistedActs.size() > 1) {
            status.addValidationError(Fields.vehicleNumber,
                    format(filesImporterMessagesBundle.getString(TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR),
                            transshipmentActData.getDto().getVehicleNumber(),
                            operation == Operation.DISPATCH
                                    ? filesImporterMessagesBundle.getString(OF_DISPATCH)
                                    : filesImporterMessagesBundle.getString(OF_RECEIPT)));
            uploadAct.failed(transshipmentActData.getDto().getId());
            saved.addPosition(new TransshipmentActPositionSaved(position,
                    processingPosition.getCustomsCargoDeclaration(),
                    processingPosition.getContainerNumber(),
                    null,
                    processingPosition.getPositionAmount()));

            return null;
        }

        if (operation == Operation.DISPATCH) {
            if (uploadAct.isPreviousActsDataExists(transshipmentActData.getDto().getId())) {
                Optional<TransshipmentActDto> previous =
                        uploadAct.findPreviousAct(transshipmentActData.getDto().getId());
                if (previous.isPresent()) {
                    processingPosition.setPreviousAct(previous.get());
                } else {
                    String messageDetails = formMessageDetails(transshipmentActData, shipment, false);
                    status.addValidationError("previousActNumber",
                            format(filesImporterMessagesBundle.getString(ARRIVAL_DATE_NOT_DETERMINED), messageDetails));
                    uploadAct.failed(transshipmentActData.getDto().getId());
                }
            } else {
                LocalDate dateTill =
                        Optionals.firstNonEmpty(() -> Optional.ofNullable(transshipmentActData.getDrainTillDate()),
                                () -> Optional.ofNullable(transshipmentActData.getDrainActDate()))
                        .orElseGet(entity::getDate);
                Collection<TransshipmentActDto> foundPreviousActs = findExistedActs(Operation.RECEIPT,
                        shipment.getCode(),
                        drainShipmentConditionFilter,
                        null,
                        shipment.getDestinationStation(),
                        dateTill,
                        true);
                if (foundPreviousActs.size() == 1) {
                    TransshipmentActDto finalEntity = entity;

                    foundPreviousActs.stream()
                            .findFirst()
                            .ifPresent(act -> {
                                processingPosition.setPreviousAct(act);
                                finalEntity.setMaterial(act.getMaterial());
                            });
                } else if (foundPreviousActs.size() > 1) {
                    status.addValidationError(Fields.vehicleNumber,
                            format(filesImporterMessagesBundle.getString(TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR),
                                    transshipmentActData.getDto().getVehicleNumber(),
                                    filesImporterMessagesBundle.getString(OF_RECEIPT)));
                } else {
                    String messageDetails = formMessageDetails(transshipmentActData, shipment, false);
                    status.addValidationError("previousActNumber",
                            format(filesImporterMessagesBundle.getString(ARRIVAL_DATE_NOT_DETERMINED), messageDetails));
                }
            }

            if (processingPosition.getPreviousAct() != null) {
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

                    uploadAct.setupAvailableShipmentAmount(shipment, previousActsAmount);
                }

                BigDecimal nextActsAmount = transshipmentActs.getNextActsAmount(previous.getId(), shipment.getId())
                        .subtract(processingPosition.getPreviousPositionAmount())
                        .add(processingPosition.getPositionAmount());

                if (nextActsAmount.compareTo(previousActsAmount) > 0) {
                    if (!lastShipment) {
                        BigDecimal amountExcess = nextActsAmount.subtract(previousActsAmount);
                        BigDecimal correctedPositionAmount = processingPosition.getPositionAmount()
                                .subtract(amountExcess);
                        processingPosition.setPositionAmount(correctedPositionAmount);
                    } else {
                        if (remainsFailedActs.add(entity.getId())) {
                            String messageDetails = formMessageDetails(transshipmentActData, shipment, true);

                            status.addValidationError("actAmount",
                                    format(filesImporterMessagesBundle.getString(
                                            AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED),
                                            extractField(transshipmentActData.getDto(),
                                                    TransshipmentActUploadDto::getVehicleNumber), messageDetails));

                            uploadAct.getDtoIdsForAct(entity)
                                    .forEach(uploadAct::failed);
                        }
                        uploadAct.failed(transshipmentActData.getDto().getId());
                    }
                }

                if (previous.getDate().isAfter(entity.getDate())) {
                    status.addValidationError("loadingActDate",
                            format(filesImporterMessagesBundle.getString(RECEIPT_DATE_IS_AFTER_DISPATCH_ACT),
                                    previous.getDate(),
                                    position.getShipment().getVehicleNumber(),
                                    entity.getDate()));
                    uploadAct.failed(transshipmentActData.getDto().getId());
                }
            }
        }

        processingPosition.setCargoManifestStampDate(transshipmentActData.getCargoManifestStampDate());
        processingPosition.setLoadingOrderDate(transshipmentActData.getLoadingOrderDate());
        processingPosition.setLoadingOrderNumber(transshipmentActData.getLoadingOrderNumber());
        saved.addPosition(new TransshipmentActPositionSaved(processingPosition.getPosition(),
                processingPosition.getCustomsCargoDeclaration(),
                processingPosition.getContainerNumber(),
                processingPosition.getPreviousAct(),
                processingPosition.getPositionAmount()));

        if (operation == Operation.RECEIPT) {
            if (uploadAct.isProcessedShipment(shipment, saved.getTransshipmentAct().getId())) {
                status.addValidationError(Fields.vehicleNumber,
                        filesImporterMessagesBundle.getString(SPLIT_SHIPMENTS_IN_DIFFERENT_RECEIPTS));

                uploadAct.getDtoIdsForAct(saved.getTransshipmentAct())
                        .forEach(uploadAct::failed);
            }
        }

        return processingPosition;
    }

    private ProcessingPosition createProcessingPosition(Operation operation,
                                                        TransshipmentActData transshipmentActData,
                                                        ShipmentDto shipment,
                                                        UomDto tonUom) {
        TransshipmentActPositionDto position = TransshipmentActPositionDto.builder()
                .shipment(shipment)
                .amount(buildAmount(BigDecimal.ZERO, tonUom))
                .build();

        ProcessingPosition processingPosition = new ProcessingPosition(transshipmentActData.getDto().getId());
        processingPosition.setPosition(position);
        processingPosition.setContainerNumber(getContainerNumber(operation, transshipmentActData.getDto()));

        fillCustomsCargoDeclaration(operation,
                processingPosition,
                transshipmentActData.getDto(),
                position.getShipment());

        return processingPosition;
    }

    private boolean isValidActDate(Operation operation,
                                   TransshipmentActDto found,
                                   TransshipmentActDto entity,
                                   TransshipmentActData transshipmentActData) {
        if (operation == Operation.RECEIPT && transshipmentActData.getDrainTillDate() != null) {
            return !found.getDate().isAfter(transshipmentActData.getDrainTillDate());
        }
        return found.getDate().equals(entity.getDate());
    }

    private boolean isSamePositions(@NonNull TransshipmentActPositionDto source,
                                    @NonNull ProcessingPosition compared) {
        return Objects.equals(source.getShipment(), compared.getPosition().getShipment())
                && Objects.equals(source.getContainerNumber(), compared.getContainerNumber())
                && !Boolean.TRUE.equals(source.getRouteChangeIndicator())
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
                                        Status.Builder<TransshipmentActDto> status,
                                        String username) {
        if (entity.getOperation() == Operation.DISPATCH && SEA.equals(entity.getShipmentCondition().getCode())) {
            tankerloadService.findTankerloadPosition(entity)
                    .ifPresentOrElse(p -> modifyingAct.setTankerloadPosition(p),
                            () -> status.addWarning(Status.Message.Scope.GLOBAL, format(
                               filesImporterMessagesBundle.getString(THERE_IS_NO_NOMINATION_FOR_TANKER), username)));
        }
    }

    private void fillAdditionalDocuments(TransshipmentActDto entity,
                                         Collection<ProcessingPosition> positions,
                                         ModifyingAct modifyingAct) {
        if (entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())) {

            //TODO: refactor WITHOUT_NUMBER storage!
            Collection<AdditionalDocumentDto> cargoManifestStampDates = positions.stream()
                    .map(ProcessingPosition::getCargoManifestStampDate)
                    .filter(Objects::nonNull)
                    .distinct()
                    .map(date -> buildAdditionalDocument(CARGO_MANIFEST_STAMP_DATE,
                            Constants.WITHOUT_NUMBER,
                            date,
                            date))
                    .collect(Collectors.toList());

            addAdditionalDocumentsToAct(modifyingAct, CARGO_MANIFEST_STAMP_DATE, cargoManifestStampDates);

            Collection<AdditionalDocumentDto> loadingOrders = positions.stream()
                    .filter(p -> p.getLoadingOrderDate() != null && StringUtils.hasText(p.getLoadingOrderNumber()))
                    .map(p -> Pair.of(p.getLoadingOrderNumber(), p.getLoadingOrderDate()))
                    .distinct()
                    .map(p -> buildAdditionalDocument(LOADING_ORDER, p.getFirst(), p.getSecond(), p.getSecond()))
                    .collect(Collectors.toList());

            addAdditionalDocumentsToAct(modifyingAct, LOADING_ORDER, loadingOrders);
        }
    }

    private AdditionalDocumentDto buildAdditionalDocument(AdditionalDocumentType documentType,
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

    private void addAdditionalDocumentsToAct(ModifyingAct modifyingAct,
                                             AdditionalDocumentType documentType,
                                             Collection<AdditionalDocumentDto> additionalDocuments) {
        if (!CollectionUtils.isEmpty(additionalDocuments)) {
            modifyingAct.getAdditionalDocuments()
                    .removeIf(d -> d.getType() == documentType);

            modifyingAct.getAdditionalDocuments()
                    .addAll(additionalDocuments);
        }
    }

    private void fillDocumentValue(TransshipmentActDto entity,
                                   TransshipmentActUploadDto dto,
                                   BigDecimal conversionRate,
                                   ModifyingAct modifyingAct,
                                   Status.Builder<TransshipmentActDto> status) {
        if (entity.getOperation() == Operation.DISPATCH && StringUtils.hasText(dto.getLoadingAmountTotal())) {
            BigDecimal documentValue = ConversionUtils.convertToExistBigDecimal(
                    dto.getLoadingAmountTotal()).multiply(conversionRate);
            BigDecimal sum = modifyingAct.getProcessingPositions()
                    .stream()
                    .map(a -> a.positionAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (sum.compareTo(documentValue) < 0) {
                String messageDetails = format(filesImporterMessagesBundle.getString("formattedVolumeDetails"),
                        documentValue.subtract(sum),
                        entity.getNumber(),
                        entity.getDate());

                status.addWarning(Status.Message.Scope.GLOBAL,
                        format(filesImporterMessagesBundle.getString(FOUND_LEFTOVER), messageDetails));
            }
            modifyingAct.setDocumentValue(documentValue);
        }
    }

    private String getContainerNumber(Operation operation, TransshipmentActUploadDto dto) {
        if (operation == Operation.DISPATCH && StringUtils.hasText(dto.getLoadingContainerNumber())) {
            return dto.getLoadingContainerNumber().strip();
        }
        return null;
    }

    private void fillCustomsCargoDeclaration(Operation operation,
                                             ProcessingPosition position,
                                             TransshipmentActUploadDto dto,
                                             ShipmentDto shipment) {
        String customsCargoDeclaration = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getCustomsCargoDeclaration())
                        .filter(i -> operation == Operation.DISPATCH)
                        .map(String::strip)
                        .filter(StringUtils::hasText),
                () -> Optional.ofNullable(shipment.getCcd())
                        .map(String::strip)
                        .filter(StringUtils::hasText))
                .orElse(null);
        position.setCustomsCargoDeclaration(customsCargoDeclaration);
    }

    private Collection<TransshipmentActDto> findExistedActs(Operation operation,
                                                         String shipmentCode,
                                                         ShipmentConditionDto shipmentCondition,
                                                         TransshipmentActTypeDto actType,
                                                         RouteNodeDto transshipmentPoint,
                                                         LocalDate dateTill,
                                                         Boolean onlyFirstTransportLeg) {
        return findExistedActs(operation,
                shipmentCode,
                shipmentCondition,
                actType,
                transshipmentPoint,
                dateTill,
                onlyFirstTransportLeg,
                null,
                null,
                null);
    }

    private Collection<TransshipmentActDto> findExistedActs(Operation operation,
                                                         String shipmentCode,
                                                         ShipmentConditionDto shipmentCondition,
                                                         TransshipmentActTypeDto actType,
                                                         RouteNodeDto transshipmentPoint,
                                                         LocalDate dateTill,
                                                         Boolean onlyFirstTransportLeg,
                                                         String vehicleNumber,
                                                         LocalDate actDate,
                                                         String number) {
        return transshipmentActService.getActs(
                TransshipmentActSearchCriteria.builder()
                        .number(number)
                        .actDate(actDate)
                        .operation(operation)
                        .dateTill(dateTill)
                        .actTypeId(actType == null
                                ? null
                                : actType.getId())
                        .transshipmentPointId(transshipmentPoint == null
                                ? null
                                : transshipmentPoint.getId())
                        .cargoType(OIL_PRODUCT)
                        .shipmentConditionId(shipmentCondition == null
                                ? null
                                : shipmentCondition.getId())
                        .shipmentCode(shipmentCode)
                        .onlyFirstTransportLeg(onlyFirstTransportLeg)
                        .vehicleNumber(vehicleNumber)
                        .onlyActive(true)
                        .build());
    }

    /**
     * Метод проверяет подходит ли создаваемый акт под разрешения инспектора.
     */
    private boolean checkActMatchForPermissions(TransshipmentActDto entity,
                                                List<TransshipmentActData> uploadActPositions,
                                                UploadAct uploadAct,
                                                ShipmentConditionDto drainShipmentConditionFilter,
                                                TransshipmentActData transshipmentActData,
                                                String userCompanyId) {
        Operation operation = uploadAct.getOperation();
        List<UUID> producersId = new ArrayList<>();
        List<UUID> shipmentsId = new ArrayList<>();
        UUID productId;

        uploadActPositions.stream()
                .flatMap(pos -> pos.getShipments().stream())
                .filter(Objects::nonNull)
                .forEach(s -> {
                    shipmentsId.add(s.getId());
                    producersId.add(s.getRefinery().getId());
                });

        productId = transshipmentActData.getActMaterial(operation).getValue().getId();

        if (operation == Operation.DISPATCH) {
            Optional<TransshipmentActDto> foundAct = uploadActPositions.stream()
                    .filter(pos -> !uploadAct.isPreviousActsDataExists(pos.getDto().getId()))
                    .flatMap(p -> p.getShipments().stream())
                    .map(s -> findExistedActs(Operation.RECEIPT,
                            s.getCode(),
                            drainShipmentConditionFilter,
                            null,
                            s.getDestinationStation(),
                            transshipmentActData.getDrainActDate() == null
                                    ? entity.getDate()
                                    : transshipmentActData.getDrainActDate(),
                            true))
                    .filter(foundActList -> foundActList.size() == 1)
                    .flatMap(Collection::stream)
                    .findFirst();

            productId = foundAct.isPresent()
                    ? foundAct.get().getMaterial().getId()
                    : transshipmentActData.getActMaterial(operation).getValue().getId();
        }

        return inspectorPermissionsService.isActMatchForPermissions(
                extractField(entity.getDestinationPoint(), RouteNodeDto::getId),
                entity.getDate(),
                productId,
                entity.getCargoType(),
                producersId,
                shipmentsId,
                userCompanyId);
    }

    private void checkExistedAct(Collection<TransshipmentActDto> existedActs,
                                 TransshipmentActDto transshipmentAct,
                                 Builder<TransshipmentActDto> status,
                                 TransshipmentActSaved actSaved) {
        if (existedActs.size() == 1) {
            TransshipmentActDto existed = existedActs.stream()
                    .findFirst()
                    .get();

            if (existed.getApprovalStatus() != null
                    && existed.getApprovalStatus() == ApprovalStatus.DRAFT) {
                transshipmentAct.setId(existed.getId());
                transshipmentAct.setLastChangeTimestamp(existed.getLastChangeTimestamp());
                transshipmentAct.setApprovalStatus(existed.getApprovalStatus());
                transshipmentAct.setApprovalStatusTimestamp(existed.getApprovalStatusTimestamp());

                String message =
                        filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
                status.addInfo(
                        format(message, existed.getNumber(), existed.getDate(), existed.getId()));
            }
            actSaved.setAction(Action.UPDATE);
        } else {
            actSaved.setAction(Action.CREATE);
        }
    }

    private AmountDto buildAmount(BigDecimal value, UomDto uom) {
        return AmountDto.builder()
                .value(value)
                .uom(uom)
                .build();
    }

    private String formMessageDetails(TransshipmentActData transshipmentActData,
                                      ShipmentDto shipment,
                                      boolean shortMessage) {
        String dtoWaybillNumber = extractField(
                transshipmentActData.getDto(), TransshipmentActUploadDto::getWaybillNumber);

        String dtoShipmentDate = extractField(
                transshipmentActData.getDto(), TransshipmentActUploadDto::getShipmentDate);

        String waybillNumber = !isBlank(dtoWaybillNumber)
                ? dtoWaybillNumber
                : shipment.getWaybillNumber();
        String shipmentDate = !isBlank(dtoShipmentDate)
                ? dtoShipmentDate
                : String.valueOf(shipment.getShipmentDate());

        if (!shortMessage) {
            String dtoVehicleNumber = extractField(transshipmentActData.getDto(),
                    TransshipmentActUploadDto::getVehicleNumber);

            String vehicleNumber = !isBlank(dtoVehicleNumber)
                    ? dtoVehicleNumber
                    : String.valueOf(shipment.getVehicleNumber());

            String shipmentData = format(filesImporterMessagesBundle.getString("formattedShipmentData"),
                    vehicleNumber, waybillNumber, shipmentDate);

            String lineNumber = format(filesImporterMessagesBundle.getString("lineNumber"),
                    extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getLineNumber));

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
        final UUID dtoId;
        @Getter(AccessLevel.PRIVATE)
        @Setter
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
        @Setter
        @Getter
        LocalDate cargoManifestStampDate;
        @Setter
        @Getter
        LocalDate loadingOrderDate;
        @Setter
        @Getter
        String loadingOrderNumber;
        @Getter
        @Setter
        TransshipmentActDto previousAct;

        public void setPosition(TransshipmentActPositionDto position) {
            this.position = position;
            if (position != null && position.getAmount() != null && position.getAmount().getValue() != null) {
                previousPositionAmount = position.getAmount().getValue();
            } else {
                previousPositionAmount = BigDecimal.ZERO;
            }
        }

        TransshipmentActPositionDto modify() {
            position.setCustomsCargoDeclaration(customsCargoDeclaration);
            position.setContainerNumber(containerNumber);
            position.setPreviousTransshipmentAct(previousAct);

            return position;
        }

        public AmountDto getAmount() {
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

        private ModifyingAct(TransshipmentActSaved savedAct) {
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
}
