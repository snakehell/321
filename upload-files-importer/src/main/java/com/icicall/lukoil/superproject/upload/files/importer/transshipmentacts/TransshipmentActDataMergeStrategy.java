package com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubs;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.transshipmentacts.TransshipmentActData.EntityField;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.DATES_MISMATCHED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.OF_DISPATCH;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.OF_RECEIPT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPMENT_ALREADY_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TOO_MANY_TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActDataMergeStrategy
        implements DtoMergeStrategy<TransshipmentActsData, TransshipmentAct> {
    ResourceBundle filesImporterMessagesBundle;
    TankerService tankerService;
    TransshipmentActs transshipmentActs;
    TransshipmentActTypes transshipmentActTypes;
    TankerloadService tankerloadService;
    TransportHubs transportHubs;

    @Override
    public void merge(TransshipmentActsData transshipmentActsData,
                      TransshipmentAct entity,
                      Builder<TransshipmentAct> status) {
        TransshipmentActData transshipmentActData = transshipmentActsData.getTransshipmentActData()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));

        entity.setCargoType(CargoType.OIL_PRODUCT);

        EntityField<String> actNumber = transshipmentActData.getActNumber(entity.getOperation());
        if (actNumber.isEmpty()) {
            status.addValidationError(actNumber.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setNumber(actNumber.getValue());
        }

        EntityField<LocalDate> actDate = transshipmentActData.getActDate(entity.getOperation());
        if (actDate.isEmpty()) {
            status.addValidationError(actDate.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setDate(actDate.getValue());
        }

        EntityField<ShipmentCondition> actShipmentCondition =
                transshipmentActData.getActShipmentCondition(entity.getOperation());
        if (actShipmentCondition.isEmpty()) {
            status.addValidationError(
                    actShipmentCondition.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setShipmentCondition(actShipmentCondition.getValue());
        }

        fillTransshipmentActType(entity, status);
        fillTanker(entity, transshipmentActData);

        final Uom uom = transshipmentActData.getUom();
        if (uom == null) {
            status.addValidationError(Fields.uomCode, filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        final ShipmentCondition shipmentCondition = transshipmentActData.getShipmentCondition();
        if (shipmentCondition == null) {
            status.addValidationError(Fields.shipmentConditionCode,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        if (status.hasErrors()) {
            return;
        }

        EntityField<RouteNode> transshipmentPoint =
                transshipmentActData.getActTransshipmentPoint(entity.getOperation());
        if (transshipmentPoint.isEmpty()) {
            status.addValidationError(
                    transshipmentPoint.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setTransshipmentPoint(transshipmentPoint.getValue());
        }

        final Uom tonUom = transshipmentActData.getTonUom();
        final BigDecimal conversionRate = UomUtils.getConversionRate(uom.getCode(), tonUom.getCode());
        //TODO: refactor
        final ShipmentCondition drainShipmentConditionFilter =
                Optional.ofNullable(transshipmentActData.getActShipmentCondition(Operation.RECEIPT))
                        .map(EntityField::getValue)
                        .orElse(shipmentCondition);

        final Collection<UniquePositionData> allShipmentIds = transshipmentActsData.getTransshipmentActData()
                .stream()
                .filter(pos -> pos.getShipment() != null)
                .map(pos -> new UniquePositionData(pos.getShipment().getId(),
                        getContainerNumber(entity.getOperation(), pos.getDto())))
                .collect(Collectors.toSet());

        Map<UUID, TransshipmentAct> existedActs = new HashMap<>();

        final Collection<ProcessingPosition> processingPositions = transshipmentActsData.getTransshipmentActData()
                .stream()
                .map(p -> {
                    Shipment shipment = p.getShipment();
                    if (shipment != null) {
                        if (shipment.getShipmentDate().isAfter(entity.getDate())) {
                            status.addValidationError(Fields.waybillNumber,
                                    filesImporterMessagesBundle.getString(DATES_MISMATCHED));
                            transshipmentActsData.failed(p.getDto().getId());
                            return null;
                        }

                        Operation operation = entity.getOperation();

                        ProcessingPosition processingPosition = new ProcessingPosition(p.getDto().getId());

                        TransshipmentActPosition position = new TransshipmentActPosition();
                        position.setShipment(shipment);

                        processingPosition.setPosition(position);

                        val positionAmountField = p.getActPositionAmount(operation);
                        if (positionAmountField.isEmpty()) {
                            status.addValidationError(positionAmountField.getFieldName(),
                                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
                            transshipmentActsData.failed(p.getDto().getId());
                            return null;
                        }

                        val positionAmount = positionAmountField.getValue().multiply(conversionRate);
                        position.setAmount(new Amount(positionAmount, tonUom));

                        fillCustomsCargoDeclaration(processingPosition, p.getDto(), position.getShipment());
                        String containerNumber = getContainerNumber(operation, p.getDto());
                        processingPosition.setContainerNumber(containerNumber);

                        Collection<TransshipmentAct> foundReceiptActs = findExistedActs(entity.getOperation(),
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
                                operation == Operation.RECEIPT);

                        if (foundReceiptActs.size() == 1) {
                            TransshipmentAct found = foundReceiptActs.stream()
                                    .findFirst()
                                    .get();

                            final Collection<UniquePositionData> existedActShipmentIds = found.getPositions()
                                    .stream()
                                    .filter(pos -> !pos.isDeleted())
                                    .map(pos -> {
                                        UUID shipmentId = pos.getInventoryPositionSurplus() != null
                                                ? null
                                                : pos.getShipment().getId();
                                        return new UniquePositionData(shipmentId, pos.getContainerNumber());
                                    })
                                    .collect(Collectors.toSet());

                            boolean sameAct = existedActShipmentIds.size() == allShipmentIds.size()
                                    && existedActShipmentIds.containsAll(allShipmentIds);

                            if (sameAct) {
                                existedActs.put(found.getId(), found);
                            }

                            LocalDate actDateUpperBound = operation == Operation.DISPATCH
                                    ? null
                                    : p.getActDate(Operation.DISPATCH).getValue();

                            boolean foundActApproved = found.getApproval() != null
                                    && found.getApproval().getStatus() == Approval.Status.APPROVED;

                            boolean foundActDateIsInvalid = actDateUpperBound != null
                                    && found.getDate().isAfter(actDateUpperBound);
                            boolean foundActTransshipmentPointIsInvalid = entity.getTransshipmentPoint() != null
                                    && operation == Operation.RECEIPT
                                    && transportHubs.findTransportRouteNodes(
                                            List.of(found.getTransshipmentPoint().getId(),
                                                    entity.getTransshipmentPoint().getId()))
                                        .size() > 1;

                            if (foundActApproved
                                    || ((foundActDateIsInvalid || foundActTransshipmentPointIsInvalid) && !sameAct)) {
                                status.addValidationError(Fields.drainActNumber,
                                        format(filesImporterMessagesBundle.getString(SHIPMENT_ALREADY_RECEIVED),
                                                p.getDto().getVehicleNumber(),
                                                found.getNumber(),
                                                found.getDate()));
                                transshipmentActsData.failed(p.getDto().getId());
                                return null;
                            } else {
                                Optional<TransshipmentActPosition> foundPosition = found.getPositions()
                                        .stream()
                                        .filter(pos -> !pos.isDeleted())
                                        .filter(pos -> pos.getShipment() != null
                                                && pos.getInventoryPositionSurplus() == null)
                                        .filter(pos -> Objects.equals(pos.getShipment().getId(), shipment.getId()))
                                        .filter(pos -> Objects.equals(pos.getContainerNumber(),
                                                processingPosition.getContainerNumber()))
                                        .findFirst();
                                if (foundPosition.isPresent()) {
                                    TransshipmentActPosition fp = foundPosition.get();

                                    processingPosition.setPosition(fp);
                                    processingPosition.setExisted(true);
                                    updateExistedPosition(fp, found, new Amount(positionAmount, tonUom));

                                    transshipmentActsData.addUpdatedAct(p.getDto().getId(), found);

                                    String message = filesImporterMessagesBundle.getString(
                                            UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
                                    status.addInfo(
                                            format(message, found.getNumber(), found.getDate(), found.getId()));

                                }
                            }
                        } else if (foundReceiptActs.size() > 1) {
                            status.addValidationError(Fields.vehicleNumber,
                                    format(filesImporterMessagesBundle.getString(TOO_MANY_TRANSSHIPMENT_ACTS),
                                            p.getDto().getVehicleNumber(),
                                            operation == Operation.DISPATCH
                                                    ? filesImporterMessagesBundle.getString(OF_DISPATCH)
                                                    : filesImporterMessagesBundle.getString(OF_RECEIPT)));
                            transshipmentActsData.failed(p.getDto().getId());
                            return null;
                        }

                        if (operation == Operation.DISPATCH) {
                            if (transshipmentActsData.isPreviousActsDataExists(p.getDto().getId())) {
                                Optional<TransshipmentAct> previous =
                                        transshipmentActsData.findPreviousAct(p.getDto().getId());
                                if (previous.isPresent()) {
                                    position.setPreviousTransshipmentAct(previous.get());
                                } else {
                                    status.addValidationError("previousActNumber",
                                            filesImporterMessagesBundle.getString(UNKNOWN_OBJECT));
                                }
                            } else {
                                Collection<TransshipmentAct> foundPreviousActs = findExistedActs(Operation.RECEIPT,
                                        shipment.getCode(),
                                        drainShipmentConditionFilter,
                                        null,
                                        shipment.getDestinationStation(),
                                        transshipmentActData.getDrainActDate() == null
                                                ? entity.getDate()
                                                : transshipmentActData.getDrainActDate(),
                                        true);
                                if (foundPreviousActs.size() == 1) {
                                    foundPreviousActs.stream()
                                            .findFirst()
                                            .ifPresent(processingPosition::setPreviousAct);
                                } else if (foundPreviousActs.size() > 1) {
                                    status.addValidationError(Fields.vehicleNumber,
                                            format(filesImporterMessagesBundle.getString(TOO_MANY_TRANSSHIPMENT_ACTS),
                                                    p.getDto().getVehicleNumber(),
                                                    filesImporterMessagesBundle.getString(OF_RECEIPT)));
                                } else {
                                    status.addValidationError(Fields.vehicleNumber,
                                            format(filesImporterMessagesBundle.getString(MISSING_TRANSSHIPMENT_ACTS),
                                                    p.getDto().getVehicleNumber(),
                                                    filesImporterMessagesBundle.getString(OF_RECEIPT)));
                                }
                            }
                        }
                        return processingPosition;
                    }
                    status.addValidationError(Fields.waybillNumber,
                            format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                                    p.getDto().getWaybillNumber()));
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new));

        EntityField<MaterialTechnicalResource> material = transshipmentActData.getActMaterial(entity.getOperation());
        if (material.isEmpty()) {
            status.addValidationError(material.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setMaterial(material.getValue());
        }

        if (status.hasErrors()) {
            return;
        }

        boolean updateExistedAct = existedActs.values().size() == 1;

        Collection<TransshipmentActPosition> positions = processingPositions.stream()
                .filter(p -> updateExistedAct || !p.isExisted())
                .map(ProcessingPosition::modify)
                .collect(Collectors.toCollection(ArrayList::new));

        if (!positions.isEmpty()) {
            BigDecimal amount = positions
                    .stream()
                    .map(TransshipmentActPosition::getAmount)
                    .map(Amount::getValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            entity.setAmount(new Amount(amount, tonUom));
            entity.setApproval(new Approval());

            checkExistedAct(existedActs.values(), entity, status);

            positions.forEach(p -> {
                p.setTransshipmentAct(entity);
                entity.getPositions().add(p);
            });

            entity.setDestinationPoint(transshipmentActData.getActDestinationPoint(entity.getOperation()));
            fillTankerloadPosition(entity);
            fillDocumentValue(entity, transshipmentActData.getDto(), conversionRate);
            fillAdditionalDocuments(entity, transshipmentActData);

            processingPositions.stream()
                    .filter(p -> updateExistedAct || !p.isExisted())
                    .forEach(d -> transshipmentActsData.addUpdatedAct(d.getDtoId(), entity));
        }
    }

    /**
     * По умолчанию все объемы сохранены в тоннах.
     */
    private void updateExistedPosition(TransshipmentActPosition existedPosition,
                                       TransshipmentAct existedAct,
                                       Amount newAmount) {
        Amount existedPositionAmount = existedPosition.getAmount();
        boolean amountChanged = existedPositionAmount.getValue().compareTo(newAmount.getValue()) != 0;

        existedPosition.setAmount(newAmount);
        if (amountChanged) {
            BigDecimal newActAmount = existedAct.getAmount()
                    .getValue()
                    .subtract(existedPositionAmount.getValue())
                    .add(newAmount.getValue());

            existedAct.getAmount().setValue(newActAmount);
        }
    }

    private void fillTransshipmentActType(TransshipmentAct entity,
                                          Builder<TransshipmentAct> status) {
        if (entity.getShipmentCondition() == null) {
            return;
        }

        ShipmentCondition shipmentCondition = entity.getShipmentCondition();

        val shipmentConditionFilter = ShipmentConditionDto.builder()
                .id(shipmentCondition.getId())
                .code(shipmentCondition.getCode())
                .build();

        ActionType actionType = entity.getOperation() == Operation.RECEIPT
                ? ActionType.RECEIPT
                : ActionType.DISPATCH;

        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(actionType)
                .shipmentCondition(shipmentConditionFilter)
                .outside(false)
                .build();

        val foundTransshipmentActType = transshipmentActTypes.find(searchCriteria);
        if (foundTransshipmentActType.isPresent()) {
            entity.setActType(foundTransshipmentActType.get());
        } else {
            status.addValidationError("transshipmentActType",
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            String.format("shipmentCondition - %s, action type - %s",
                                    shipmentCondition.getCode(),
                                    actionType.name())));
        }
    }

    private void fillTanker(TransshipmentAct entity, TransshipmentActData transshipmentActData) {
        if (entity.getOperation() == Operation.DISPATCH && SEA.equals(entity.getShipmentCondition().getCode())) {
            Optional.ofNullable(transshipmentActData.getTankerName())
                    .map(t -> TankerSearchCriteria.builder().name(t).build())
                    .flatMap(tankerService::find)
                    .ifPresent(entity::setTanker);
        }
    }

    private void fillTankerloadPosition(TransshipmentAct entity) {
        if (entity.getOperation() == Operation.DISPATCH && SEA.equals(entity.getShipmentCondition().getCode())) {
            tankerloadService.findTankerloadPosition(entity)
                    .ifPresent(tp -> entity.getPositions()
                            .stream()
                            .filter(p -> !p.isDeleted())
                            .forEach(pos -> pos.setTankerloadPosition(tp)));
        }
    }

    private void fillAdditionalDocuments(TransshipmentAct entity, TransshipmentActData transshipmentActData) {
        if (entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())
                && transshipmentActData.getCargoManifestStampDate() != null) {

            AdditionalDocument cargoManiestStampDate = new AdditionalDocument();
            cargoManiestStampDate.setType(CARGO_MANIFEST_STAMP_DATE);
            cargoManiestStampDate.setStampDate(transshipmentActData.getCargoManifestStampDate());
            cargoManiestStampDate.setDate(transshipmentActData.getCargoManifestStampDate());

            //TODO: refactor!
            cargoManiestStampDate.setNumber(Constants.WITHOUT_NUMBER);

            entity.setAdditionalDocuments(List.of(cargoManiestStampDate));
        }
    }

    private void fillDocumentValue(TransshipmentAct entity,
                                   TransshipmentActUploadDto dto,
                                   BigDecimal conversionRate) {
        if (StringUtils.hasText(dto.getLoadingAmountTotal())) {
            entity.setDocumentValue(
                    ConversionUtils.convertToExistBigDecimal(dto.getLoadingAmountTotal()).multiply(conversionRate));
        }
    }

    private String getContainerNumber(Operation operation, TransshipmentActUploadDto dto) {
        if (operation == Operation.DISPATCH && StringUtils.hasText(dto.getLoadingContainerNumber())) {
            return dto.getLoadingContainerNumber().strip();
        }
        return null;
    }

    private void fillCustomsCargoDeclaration(ProcessingPosition position,
                                             TransshipmentActUploadDto dto,
                                             Shipment shipment) {
        String customsCargoDeclaration = Optionals.firstNonEmpty(
                () -> Optional.ofNullable(dto.getCustomsCargoDeclaration())
                        .map(String::strip)
                        .filter(StringUtils::hasText),
                () -> Optional.ofNullable(shipment.getCcd())
                        .map(String::strip)
                        .filter(StringUtils::hasText))
                .orElse(null);
        position.setCustomsCargoDeclaration(customsCargoDeclaration);
    }

    private Collection<TransshipmentAct> findExistedActs(Operation operation,
                                                         String shipmentCode,
                                                         ShipmentCondition shipmentCondition,
                                                         TransshipmentActType actType,
                                                         RouteNode transshipmentPoint,
                                                         LocalDate dateTill,
                                                         Boolean onlyFirstTransportLeg) {
        return transshipmentActs.getActs(
                TransshipmentActSearchCriteria.builder()
                        .operation(mapOperation(operation))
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
                        .build());
    }

    private void checkExistedAct(Collection<TransshipmentAct> existedActs,
                                 TransshipmentAct transshipmentAct,
                                 Builder<TransshipmentAct> status) {
        if (existedActs.size() == 1) {
            TransshipmentAct existed = existedActs.stream()
                    .findFirst()
                    .get();

            if (existed.getApproval() != null
                    && existed.getApproval().getStatus() == Approval.Status.DRAFT) {
                transshipmentAct.setId(existed.getId());
                transshipmentAct.setLastChangeTimestamp(existed.getLastChangeTimestamp());
                transshipmentAct.setApproval(existed.getApproval());

                //TODO: refactor deleted positions saving
                existed.getPositions()
                        .stream()
                        .filter(TransshipmentActPosition::isDeleted)
                        .forEach(p -> {
                            p.setTransshipmentAct(transshipmentAct);
                            transshipmentAct.getPositions().add(p);
                        });

                String message =
                        filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
                status.addInfo(
                        format(message, existed.getNumber(), existed.getDate(), existed.getId()));
            }
        }
    }

    private com.icicall.lukoil.superproject.common.web.cargomovement.Operation mapOperation(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return RECEIPT;
        }
        if (operation == Operation.DISPATCH) {
            return DISPATCH;
        }
        return null;
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class ProcessingPosition {
        @Getter
        final UUID dtoId;
        @Setter
        TransshipmentActPosition position;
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
        TransshipmentAct previousAct;

        TransshipmentActPosition modify() {
            position.setCustomsCargoDeclaration(customsCargoDeclaration);
            position.setContainerNumber(containerNumber);
            position.setPreviousTransshipmentAct(previousAct);

            return position;
        }
    }

    @Value
    private static class UniquePositionData {
        UUID shipmentId;
        String containerNumber;
    }
}
