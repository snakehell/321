package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.integrator.importer.api.Status;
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
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocument;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActData.EntityField;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActsData.TransshipmentActPositionSaved;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActsData.TransshipmentActSaved;
import lombok.AccessLevel;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType.LOADING_ORDER;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_UP_TO_DATE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.DATES_MISMATCHED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NOT_ENOUGH_ACT_VOLUME;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NOT_ENOUGH_VOLUME_BY_CCD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.OF_DISPATCH;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.OF_RECEIPT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.SHIPMENT_ALREADY_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TOO_MANY_TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT;
import static java.text.MessageFormat.format;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActDataMergeHelper {
    //TODO: move to web
    ResourceBundle filesImporterMessagesBundle;
    TankerService tankerService;
    TransshipmentActs transshipmentActs;
    TransshipmentActTypes transshipmentActTypes;
    TankerloadService tankerloadService;
    TransportHubs transportHubs;

    public Status<TransshipmentAct> merge(TransshipmentActsData transshipmentActsData,
                                          List<TransshipmentActPosition> preprocessedPositions) {
        TransshipmentActData transshipmentActData = transshipmentActsData.getTransshipmentActData()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));

        Status.Builder<TransshipmentAct> status = Status.builder();
        TransshipmentAct entity = transshipmentActsData.create();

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
        fillVehicleNumber(entity, transshipmentActData);

        final Uom uom = transshipmentActData.getUom();
        if (uom == null) {
            status.addValidationError(Fields.uomCode, filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        final ShipmentCondition shipmentCondition = transshipmentActData.getShipmentCondition();
        if (shipmentCondition == null) {
            status.addValidationError(Fields.shipmentConditionCode,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        final TransshipmentActSaved actSaved = transshipmentActsData.addSaved(new TransshipmentActSaved(entity));
        actSaved.setImportStatusBuilder(status);

        if (status.hasErrors()) {
            return transshipmentActsData.getImportStatus();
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
        Map<UUID, TransshipmentAct> existedActs = new HashMap<>();
        Map<UUID, TransshipmentAct> updatedActs = new HashMap<>();
        Set<UUID> remainsFailedActs = new HashSet<>();

        Collection<ProcessingPosition> processingPositions;

        if (transshipmentActData.isEnabledFifo()) {
            processingPositions = buildProcessingPositions(entity,
                    preprocessedPositions,
                    transshipmentActsData,
                    transshipmentActData,
                    existedActs,
                    actSaved,
                    status);
        } else {
            processingPositions = buildProcessingPositions(entity,
                    transshipmentActsData,
                    existedActs,
                    updatedActs,
                    remainsFailedActs,
                    tonUom,
                    conversionRate,
                    drainShipmentConditionFilter,
                    actSaved,
                    status);
        }

        if (entity.getMaterial() == null) {
            EntityField<MaterialTechnicalResource> material =
                    transshipmentActData.getActMaterial(entity.getOperation());
            if (material.isEmpty()) {
                status.addValidationError(material.getFieldName(),
                        filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            } else {
                entity.setMaterial(material.getValue());
            }
        }

        if (status.hasErrors() || transshipmentActsData.isPositionImportFailed()) {
            transshipmentActsData.setImportStatus(status.build());
            return transshipmentActsData.getImportStatus();
        }

        updatedActs.forEach(transshipmentActsData::addUpdatedAct);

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

            checkExistedAct(existedActs.values(), entity, status, actSaved);

            positions.forEach(p -> {
                p.setTransshipmentAct(entity);
                entity.getPositions().add(p);
            });

            entity.setDestinationPoint(transshipmentActData.getActDestinationPoint(entity.getOperation()));
            fillTankerloadPosition(entity);
            fillDocumentValue(entity, transshipmentActData.getDto(), conversionRate);
            fillAdditionalDocuments(entity, processingPositions);

            BigDecimal nextActsAmount = transshipmentActs.getNextActsAmount(entity.getId());

            if (nextActsAmount.compareTo(entity.getAmount().getValue()) > 0) {
                if (remainsFailedActs.add(entity.getId())) {
                    status.addValidationError("actAmount",
                            filesImporterMessagesBundle.getString(NOT_ENOUGH_ACT_VOLUME));

                    transshipmentActsData.getDtoIdsForAct(entity)
                            .forEach(transshipmentActsData::failed);
                }
            } else {
                processingPositions.stream()
                        .filter(p -> updateExistedAct || !p.isExisted())
                        .forEach(d -> transshipmentActsData.addUpdatedAct(d.getDtoId(), entity));
            }
        }

        transshipmentActsData.setImportStatus(status.build());
        return transshipmentActsData.getImportStatus();
    }

    private Collection<ProcessingPosition> buildProcessingPositions(TransshipmentAct entity,
                                                                List<TransshipmentActPosition> preprocessedPositions,
                                                                TransshipmentActsData actsData,
                                                                TransshipmentActData transshipmentActData,
                                                                Map<UUID, TransshipmentAct> existedActs,
                                                                TransshipmentActSaved transshipmentActSaved,
                                                                Status.Builder<TransshipmentAct> status) {
        Operation operation = entity.getOperation();

        val loadingAmountField = transshipmentActData.getActPositionAmount(operation);
        if (loadingAmountField.isEmpty()) {
            status.addValidationError(loadingAmountField.getFieldName(),
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            actsData.failed(transshipmentActData.getDto().getId());
            return Collections.emptyList();
        }

        BigDecimal loadingAmount = loadingAmountField.getValue();
        String customsCargoDeclaration = Optional.ofNullable(transshipmentActData.getDto().getCustomsCargoDeclaration())
                .map(String::strip)
                .filter(StringUtils::hasText)
                .orElse(null);

        Collection<TransshipmentAct> foundExistedActs = findExistedActs(entity.getOperation(),
                null,
                entity.getShipmentCondition(),
                entity.getActType(),
                entity.getTransshipmentPoint(),
                null,
                false,
                entity.getVehicleNumber(),
                entity.getDate(),
                entity.getNumber(),
                true);

        if (foundExistedActs.size() == 1) {
            TransshipmentAct found = foundExistedActs.stream()
                    .findFirst()
                    .get();

            existedActs.put(found.getId(), found);

            actsData.getSaved().clear();
            TransshipmentActSaved actSaved = actsData.addSaved(new TransshipmentActSaved(found));
            actSaved.setAction(Action.UPDATE);
            actSaved.setImportStatusBuilder(status);

            boolean foundActApproved = found.getApproval() != null
                    && found.getApproval().getStatus() == Approval.Status.APPROVED;

            if (foundActApproved) {
                status.addValidationError(Fields.loadingActNumber,
                        format(filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                                found.getNumber(),
                                found.getDate(),
                                found.getId()));
                actsData.failed(transshipmentActData.getDto().getId());
                actSaved.addPosition(TransshipmentActPositionSaved.empty());
                return Collections.emptyList();
            } else {
                entity.setMaterial(found.getMaterial());
                List<TransshipmentActPosition> existedPositions = found.getPositions()
                        .stream()
                        .filter(pos -> !pos.isDeleted())
                        .collect(Collectors.toCollection(ArrayList::new));

                BigDecimal total = existedPositions.stream()
                        .map(TransshipmentActPosition::getAmount)
                        .map(Amount::getValue)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                if (total.compareTo(loadingAmount) == 0) {
                    status.addInfo(filesImporterMessagesBundle.getString(ALREADY_UP_TO_DATE));

                    return existedPositions.stream()
                            .map(pos -> {
                                ProcessingPosition processingPosition =
                                        new ProcessingPosition(transshipmentActData.getDto().getId());
                                processingPosition.setPosition(pos);
                                processingPosition.setCustomsCargoDeclaration(customsCargoDeclaration);
                                processingPosition.setPreviousAct(pos.getPreviousTransshipmentAct());

                                actSaved.addPosition(new TransshipmentActPositionSaved(pos,
                                        processingPosition.getCustomsCargoDeclaration(),
                                        processingPosition.getPreviousAct()));

                                return processingPosition;
                            })
                            .collect(Collectors.toList());
                } else {
                    existedPositions.sort(getPositionFifoComparator());

                    List<TransshipmentActPosition> updatedPositions = new ArrayList<>();

                    for (TransshipmentActPosition position : existedPositions) {
                        BigDecimal positionAmount = position.getAmount().getValue();

                        if (loadingAmount.compareTo(positionAmount) >= 0) {
                            updatedPositions.add(position);
                            loadingAmount = loadingAmount.subtract(positionAmount);
                        } else {
                            if (loadingAmount.signum() > 0) {
                                TransshipmentActPosition remain = copyPosition(position);
                                remain.setAmount(new Amount(loadingAmount, position.getAmount().getUom()));

                                updatedPositions.add(remain);

                                position.getAmount().setValue(positionAmount.subtract(loadingAmount));
                                position.setId(UUID.randomUUID());
                                loadingAmount = BigDecimal.ZERO;
                            }

                            break;
                        }
                    }
                    existedPositions.removeAll(updatedPositions);

                    if (!existedPositions.isEmpty()) {
                        existedPositions.forEach(ep -> {
                            TransshipmentActPosition preprocessedPosition = preprocessedPositions.stream()
                                    .filter(p -> Objects.equals(
                                            p.getCustomsCargoDeclaration(),
                                            ObjectUtils.extractField(ep.getShipment(), Shipment::getCcd)))
                                    .filter(p -> p.getPreviousTransshipmentAct().getId()
                                            .equals(ep.getPreviousTransshipmentAct().getId()))
                                    .filter(p -> Objects.equals(p.getShipment(), ep.getShipment())
                                            || Objects.equals(
                                                    p.getInventoryPositionSurplus(), ep.getInventoryPositionSurplus()))
                                    .findFirst()
                                    .orElse(null);
                            if (preprocessedPosition != null) {
                                BigDecimal preprocessedPositionValue = preprocessedPosition.getAmount().getValue();
                                preprocessedPosition.getAmount()
                                        .setValue(preprocessedPositionValue.add(ep.getAmount().getValue()));
                            } else {
                                preprocessedPositions.add(ep);
                            }
                        });

                        preprocessedPositions.sort(getPositionFifoComparator());
                    }

                    if (loadingAmount.signum() > 0) {
                        for (TransshipmentActPosition position : preprocessedPositions) {
                            if (!position.getPreviousTransshipmentAct().getDate().isAfter(entity.getDate())) {
                                BigDecimal positionAmount = position.getAmount().getValue();

                                if (loadingAmount.compareTo(positionAmount) >= 0) {
                                    updatedPositions.add(position);
                                    loadingAmount = loadingAmount.subtract(positionAmount);
                                } else {
                                    if (loadingAmount.signum() > 0) {
                                        TransshipmentActPosition remain = copyPosition(position);
                                        remain.setAmount(new Amount(loadingAmount, position.getAmount().getUom()));

                                        updatedPositions.add(remain);

                                        position.getAmount().setValue(positionAmount.subtract(loadingAmount));
                                        position.setId(UUID.randomUUID());
                                        loadingAmount = BigDecimal.ZERO;
                                    }

                                    break;
                                }
                            }
                        }

                        preprocessedPositions.removeAll(updatedPositions);
                    }

                    if (loadingAmount.signum() > 0) {
                        String cars = updatedPositions.stream()
                                .map(TransshipmentActPosition::getShipment)
                                .filter(Objects::nonNull)
                                .map(Shipment::getVehicleNumber)
                                .collect(Collectors.joining(", "));
                        status.addValidationError(Fields.customsCargoDeclaration,
                                format(filesImporterMessagesBundle.getString(NOT_ENOUGH_VOLUME_BY_CCD),
                                        customsCargoDeclaration,
                                        cars));
                        actsData.failed(transshipmentActData.getDto().getId());
                        actSaved.addPosition(TransshipmentActPositionSaved.empty());
                        return Collections.emptyList();
                    } else {
                        return updatedPositions.stream()
                                .map(pos -> {
                                    ProcessingPosition processingPosition =
                                            new ProcessingPosition(transshipmentActData.getDto().getId());
                                    processingPosition.setExisted(true);
                                    processingPosition.setPosition(pos);
                                    processingPosition.setCustomsCargoDeclaration(customsCargoDeclaration);
                                    processingPosition.setPreviousAct(pos.getPreviousTransshipmentAct());

                                    actSaved.addPosition(new TransshipmentActPositionSaved(pos,
                                            processingPosition.getCustomsCargoDeclaration(),
                                            processingPosition.getPreviousAct()));

                                    return processingPosition;
                                })
                                .collect(Collectors.toList());
                    }
                }
            }
        } else if (foundExistedActs.size() > 1) {
            status.addValidationError(Fields.loadingActNumber,
                    format(filesImporterMessagesBundle.getString(TOO_MANY_TRANSSHIPMENT_ACTS),
                            entity.getNumber(),
                            entity.getDate()));
            actsData.failed(transshipmentActData.getDto().getId());
            transshipmentActSaved.addPosition(TransshipmentActPositionSaved.empty());
            return Collections.emptyList();
        } else {
            List<TransshipmentActPosition> updatedPositions = new ArrayList<>();

            for (TransshipmentActPosition position : preprocessedPositions) {
                if (!position.getPreviousTransshipmentAct().getDate().isAfter(entity.getDate())) {

                    if (entity.getMaterial() == null) {
                        entity.setMaterial(position.getPreviousTransshipmentAct().getMaterial());
                    }

                    BigDecimal positionAmount = position.getAmount().getValue();

                    if (loadingAmount.compareTo(positionAmount) >= 0) {
                        updatedPositions.add(position);
                        loadingAmount = loadingAmount.subtract(positionAmount);
                    } else {
                        if (loadingAmount.signum() > 0) {
                            TransshipmentActPosition remain = copyPosition(position);
                            remain.setAmount(new Amount(loadingAmount, position.getAmount().getUom()));

                            updatedPositions.add(remain);

                            position.getAmount().setValue(positionAmount.subtract(loadingAmount));
                            position.setId(UUID.randomUUID());
                            loadingAmount = BigDecimal.ZERO;
                        }

                        break;
                    }
                }
            }

            preprocessedPositions.removeAll(updatedPositions);

            if (loadingAmount.signum() > 0) {
                String cars = updatedPositions.stream()
                        .map(TransshipmentActPosition::getShipment)
                        .filter(Objects::nonNull)
                        .map(Shipment::getVehicleNumber)
                        .collect(Collectors.joining(", "));
                status.addValidationError(Fields.customsCargoDeclaration,
                        format(filesImporterMessagesBundle.getString(NOT_ENOUGH_VOLUME_BY_CCD),
                                customsCargoDeclaration,
                                cars));
                actsData.failed(transshipmentActData.getDto().getId());
                transshipmentActSaved.addPosition(TransshipmentActPositionSaved.empty());
                return Collections.emptyList();
            } else {
                return updatedPositions.stream()
                        .map(pos -> {
                            ProcessingPosition processingPosition =
                                    new ProcessingPosition(transshipmentActData.getDto().getId());
                            processingPosition.setPosition(pos);
                            processingPosition.setCustomsCargoDeclaration(customsCargoDeclaration);
                            processingPosition.setPreviousAct(pos.getPreviousTransshipmentAct());

                            transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(pos,
                                    processingPosition.getCustomsCargoDeclaration(),
                                    processingPosition.getPreviousAct()));

                            return processingPosition;
                        })
                        .collect(Collectors.toList());
            }
        }
    }

    private Collection<ProcessingPosition> buildProcessingPositions(TransshipmentAct entity,
                                                                    TransshipmentActsData actsData,
                                                                    Map<UUID, TransshipmentAct> existedActs,
                                                                    Map<UUID, TransshipmentAct> updatedActs,
                                                                    Set<UUID> remainsFailedActs,
                                                                    Uom tonUom,
                                                                    BigDecimal conversionRate,
                                                                    ShipmentCondition drainShipmentConditionFilter,
                                                                    TransshipmentActSaved transshipmentActSaved,
                                                                    Status.Builder<TransshipmentAct> status) {
        final Collection<UniquePositionData> allShipmentIds = actsData.getTransshipmentActData()
                .stream()
                .filter(pos -> pos.getShipment() != null)
                .map(pos -> new UniquePositionData(pos.getShipment().getId(),
                        getContainerNumber(entity.getOperation(), pos.getDto())))
                .collect(Collectors.toSet());

        return actsData.getTransshipmentActData()
                .stream()
                .map(p -> buildProcessingPosition(entity,
                        actsData,
                        p,
                        allShipmentIds,
                        existedActs,
                        updatedActs,
                        remainsFailedActs,
                        tonUom,
                        conversionRate,
                        drainShipmentConditionFilter,
                        transshipmentActSaved,
                        status))
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private Comparator<TransshipmentActPosition> getPositionFifoComparator() {
        return Comparator.<TransshipmentActPosition, LocalDate>comparing(p -> p.getPreviousTransshipmentAct().getDate())
                .thenComparing(p -> p.getPreviousTransshipmentAct().getNumber())
                .thenComparing(p -> p.getShipment() != null
                        ? p.getShipment().getVehicleNumber()
                        : null, nullsLast(naturalOrder()));
    }

    private TransshipmentActPosition copyPosition(TransshipmentActPosition source) {
        TransshipmentActPosition copy = new TransshipmentActPosition();

        copy.setId(source.getId());
        copy.setTransshipmentAct(source.getTransshipmentAct());
        copy.setPreviousTransshipmentAct(source.getPreviousTransshipmentAct());
        copy.setShipment(source.getShipment());
        copy.setContainerNumber(source.getContainerNumber());
        copy.setPlanBatch(source.getPlanBatch());
        copy.setTankerloadPosition(source.getTankerloadPosition());
        copy.setRouteChangeIndicator(source.getRouteChangeIndicator());
        copy.setInventoryPositionSurplus(source.getInventoryPositionSurplus());
        copy.setCustomsCargoDeclaration(source.getCustomsCargoDeclaration());

        return copy;
    }

    private ProcessingPosition buildProcessingPosition(TransshipmentAct entity,
                                                       TransshipmentActsData actsData,
                                                       TransshipmentActData transshipmentActData,
                                                       Collection<UniquePositionData> allShipmentIds,
                                                       Map<UUID, TransshipmentAct> existedActs,
                                                       Map<UUID, TransshipmentAct> updatedActs,
                                                       Set<UUID> remainsFailedActs,
                                                       Uom tonUom,
                                                       BigDecimal conversionRate,
                                                       ShipmentCondition drainShipmentConditionFilter,
                                                       TransshipmentActSaved transshipmentActSaved,
                                                       Status.Builder<TransshipmentAct> status) {
        Shipment shipment = transshipmentActData.getShipment();

        if (shipment != null) {
            if (shipment.getShipmentDate().isAfter(entity.getDate())) {
                status.addValidationError(Fields.waybillNumber,
                        filesImporterMessagesBundle.getString(DATES_MISMATCHED));
                actsData.failed(transshipmentActData.getDto().getId());
                transshipmentActSaved.addPosition(TransshipmentActPositionSaved.empty());
                return null;
            }

            final Operation operation = entity.getOperation();

            ProcessingPosition processingPosition = new ProcessingPosition(transshipmentActData.getDto().getId());

            TransshipmentActPosition position = new TransshipmentActPosition();
            position.setShipment(shipment);

            processingPosition.setPosition(position);

            fillCustomsCargoDeclaration(operation,
                    processingPosition,
                    transshipmentActData.getDto(),
                    position.getShipment());
            String containerNumber = getContainerNumber(operation, transshipmentActData.getDto());
            processingPosition.setContainerNumber(containerNumber);

            val positionAmountField = transshipmentActData.getActPositionAmount(operation);
            if (positionAmountField.isEmpty()) {
                status.addValidationError(positionAmountField.getFieldName(),
                        filesImporterMessagesBundle.getString(REQUIRED_FIELD));
                actsData.failed(transshipmentActData.getDto().getId());
                transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(position,
                        processingPosition.getCustomsCargoDeclaration(),
                        null));
                return null;
            }

            val positionAmount = positionAmountField.getValue().multiply(conversionRate);
            position.setAmount(new Amount(positionAmount, tonUom));

            Collection<TransshipmentAct> foundExistedActs = findExistedActs(entity.getOperation(),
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
                    null,
                    operation == Operation.DISPATCH
                            ? entity.getDate()
                            : null,
                    operation == Operation.DISPATCH
                            ? entity.getNumber()
                            : null,
                    null);

            if (foundExistedActs.size() == 1) {
                TransshipmentAct found = foundExistedActs.stream()
                        .findFirst()
                        .get();

                transshipmentActSaved = actsData.addSaved(new TransshipmentActSaved(found));
                transshipmentActSaved.setAction(Action.UPDATE);
                status = transshipmentActSaved.getImportStatusBuilder();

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

                boolean validActDate = operation != Operation.RECEIPT || found.getDate().equals(entity.getDate());

                boolean sameAct = existedActShipmentIds.size() == allShipmentIds.size()
                        && existedActShipmentIds.containsAll(allShipmentIds)
                        && validActDate;

                if (sameAct) {
                    existedActs.put(found.getId(), found);
                }

                boolean foundActApproved = found.getApproval() != null
                        && found.getApproval().getStatus() == Approval.Status.APPROVED;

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
                    actsData.failed(transshipmentActData.getDto().getId());
                    transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(position,
                            processingPosition.getCustomsCargoDeclaration(),
                            null));
                    return null;
                } else if (foundActApproved && operation == Operation.DISPATCH) {
                    status.addValidationError("actNumber",
                            format(filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                                    found.getNumber(),
                                    found.getDate(),
                                    found.getId()));
                    actsData.failed(transshipmentActData.getDto().getId());
                    transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(position,
                            processingPosition.getCustomsCargoDeclaration(),
                            null));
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

                        if (foundActApproved) {
                            String message = format(
                                    filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                                    found.getNumber(),
                                    found.getDate(),
                                    found.getId());
                            if (isSamePositions(fp, processingPosition)) {
                                actsData.addFoundAct(transshipmentActData.getDto().getId(), found);
                                status.addInfo(message);
                                transshipmentActSaved.setAction(null);
                            } else {
                                status.addValidationError("actNumber", message);
                                actsData.failed(transshipmentActData.getDto().getId());
                            }
                            transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(position,
                                    processingPosition.getCustomsCargoDeclaration(),
                                    null));
                            return null;
                        } else {
                            processingPosition.setPosition(fp);
                            processingPosition.setExisted(true);
                            updateExistedPosition(fp, found, new Amount(positionAmount, tonUom));

                            BigDecimal nextActsAmount = transshipmentActs.getNextActsAmount(found.getId());

                            if (nextActsAmount.compareTo(found.getAmount().getValue()) > 0) {
                                if (remainsFailedActs.add(found.getId())) {
                                    status.addValidationError("actAmount",
                                            filesImporterMessagesBundle.getString(NOT_ENOUGH_ACT_VOLUME));

                                    actsData.getDtoIdsForAct(found)
                                            .forEach(actsData::failed);
                                }
                                actsData.failed(transshipmentActData.getDto().getId());
                                transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(position,
                                        processingPosition.getCustomsCargoDeclaration(),
                                        null));
                                return null;
                            } else {
                                updatedActs.put(transshipmentActData.getDto().getId(), found);

                                String message =
                                        filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
                                status.addInfo(
                                        format(message, found.getNumber(), found.getDate(), found.getId()));
                            }
                        }
                    } else if (foundActApproved) {
                        status.addValidationError("actNumber",
                                format(filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                                        found.getNumber(),
                                        found.getDate(),
                                        found.getId()));
                        actsData.failed(transshipmentActData.getDto().getId());
                        transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(position,
                                processingPosition.getCustomsCargoDeclaration(),
                                null));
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
                actsData.failed(transshipmentActData.getDto().getId());
                transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(position,
                        processingPosition.getCustomsCargoDeclaration(),
                        null));

                return null;
            }

            //TODO: refactor
            Amount entityAmount = entity.getAmount();
            if (entityAmount == null) {
                entity.setAmount(new Amount(position.getAmount().getValue(), position.getAmount().getUom()));
            } else {
                entityAmount.setValue(entityAmount.getValue().add(positionAmount));
            }

            if (operation == Operation.DISPATCH) {
                if (actsData.isPreviousActsDataExists(transshipmentActData.getDto().getId())) {
                    Optional<TransshipmentAct> previous =
                            actsData.findPreviousAct(transshipmentActData.getDto().getId());
                    if (previous.isPresent()) {
                        processingPosition.setPreviousAct(previous.get());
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
                                .ifPresent(act -> {
                                    processingPosition.setPreviousAct(act);
                                    entity.setMaterial(act.getMaterial());
                                });
                    } else if (foundPreviousActs.size() > 1) {
                        status.addValidationError(Fields.vehicleNumber,
                                format(filesImporterMessagesBundle.getString(TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR),
                                        transshipmentActData.getDto().getVehicleNumber(),
                                        filesImporterMessagesBundle.getString(OF_RECEIPT)));
                    } else {
                        status.addValidationError(Fields.vehicleNumber,
                                format(filesImporterMessagesBundle.getString(MISSING_TRANSSHIPMENT_ACTS),
                                        transshipmentActData.getDto().getVehicleNumber(),
                                        filesImporterMessagesBundle.getString(OF_RECEIPT)));
                    }
                }

                if (processingPosition.getPreviousAct() != null) {
                    TransshipmentAct previous = processingPosition.getPreviousAct();
                    TransshipmentAct current =
                            Objects.requireNonNullElse(processingPosition.getPosition().getTransshipmentAct(), entity);
                    BigDecimal amount = current.getAmount().getValue();
                    if (amount.compareTo(previous.getAmount().getValue()) > 0) {
                        if (remainsFailedActs.add(current.getId())) {
                            status.addValidationError("actAmount",
                                    filesImporterMessagesBundle.getString(NOT_ENOUGH_ACT_VOLUME));

                            actsData.getDtoIdsForAct(current)
                                    .forEach(actsData::failed);
                        }
                        actsData.failed(transshipmentActData.getDto().getId());
                    }
                }
            }

            processingPosition.setCargoManifestStampDate(transshipmentActData.getCargoManifestStampDate());
            processingPosition.setLoadingOrderDate(transshipmentActData.getLoadingOrderDate());
            processingPosition.setLoadingOrderNumber(transshipmentActData.getLoadingOrderNumber());
            transshipmentActSaved.addPosition(new TransshipmentActPositionSaved(processingPosition.getPosition(),
                    processingPosition.getCustomsCargoDeclaration(),
                    processingPosition.getPreviousAct()));

            return processingPosition;
        }
        status.addValidationError(Fields.waybillNumber,
                format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                        transshipmentActData.getDto().getWaybillNumber()));
        transshipmentActSaved.addPosition(TransshipmentActPositionSaved.empty());
        return null;
    }

    private boolean isSamePositions(@NonNull TransshipmentActPosition source,
                                    @NonNull ProcessingPosition compared) {
        return Objects.equals(source, compared)
                || (Objects.equals(source.getShipment(), compared.getPosition().getShipment())
                    && Objects.equals(source.getContainerNumber(), compared.getContainerNumber())
                    && !Boolean.TRUE.equals(source.getRouteChangeIndicator())
                    && source.getInventoryPositionSurplus() == null
                    && Objects.equals(source.getCustomsCargoDeclaration(), compared.getCustomsCargoDeclaration()))
                    && source.getAmount() != null
                    && compared.getPosition().getAmount() != null
                    && source.getAmount().getValue().compareTo(compared.getPosition().getAmount().getValue()) == 0
                    && Objects.equals(source.getAmount().getUom(), compared.getPosition().getAmount().getUom());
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
        if (entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())
                && entity.getDate() != null) {
            Optional.ofNullable(transshipmentActData.getTankerName())
                    .map(t -> TankerSearchCriteria.builder()
                            .name(t)
                            .tankerNameSearchDate(entity.getDate())
                            .searchByActiveName(false)
                            .build())
                    .flatMap(tankerService::find)
                    .ifPresent(entity::setTanker);
        }
    }

    private void fillVehicleNumber(TransshipmentAct entity, TransshipmentActData transshipmentActData) {
        if (entity.getOperation() == Operation.DISPATCH
                && !SEA.equals(entity.getShipmentCondition().getCode())
                && StringUtils.hasText(transshipmentActData.getLoadingVehicleNumber())) {
            entity.setVehicleNumber(transshipmentActData.getLoadingVehicleNumber());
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

    private void fillAdditionalDocuments(TransshipmentAct entity, Collection<ProcessingPosition> positions) {
        if (entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())) {

            //TODO: refactor WITHOUT_NUMBER storage!
            Collection<AdditionalDocument> cargoManifestStampDates = positions.stream()
                    .map(ProcessingPosition::getCargoManifestStampDate)
                    .filter(Objects::nonNull)
                    .distinct()
                    .map(date -> buildAdditionalDocument(entity,
                            CARGO_MANIFEST_STAMP_DATE,
                            Constants.WITHOUT_NUMBER,
                            date,
                            date))
                    .collect(Collectors.toList());

            addAdditionalDocumentsToAct(entity, CARGO_MANIFEST_STAMP_DATE, cargoManifestStampDates);

            Collection<AdditionalDocument> loadingOrders = positions.stream()
                    .filter(p -> p.getLoadingOrderDate() != null && StringUtils.hasText(p.getLoadingOrderNumber()))
                    .map(p -> Pair.of(p.getLoadingOrderNumber(), p.getLoadingOrderDate()))
                    .distinct()
                    .map(p -> buildAdditionalDocument(entity,
                            LOADING_ORDER,
                            p.getFirst(),
                            p.getSecond(),
                            null))
                    .collect(Collectors.toList());

            addAdditionalDocumentsToAct(entity, LOADING_ORDER, loadingOrders);
        }
    }

    private AdditionalDocument buildAdditionalDocument(TransshipmentAct entity,
                                                       AdditionalDocumentType documentType,
                                                       String number,
                                                       LocalDate date,
                                                       LocalDate stampDate) {
        AdditionalDocument additionalDocument = new AdditionalDocument();

        additionalDocument.setTransshipmentAct(entity);
        additionalDocument.setType(documentType);
        additionalDocument.setNumber(number);
        additionalDocument.setDate(date);
        additionalDocument.setStampDate(stampDate);

        return additionalDocument;
    }

    private void addAdditionalDocumentsToAct(TransshipmentAct entity,
                                             AdditionalDocumentType documentType,
                                             Collection<AdditionalDocument> additionalDocuments) {
        if (!CollectionUtils.isEmpty(additionalDocuments)) {
            entity.getAdditionalDocuments()
                    .removeIf(d -> d.getType() == documentType);

            entity.getAdditionalDocuments()
                    .addAll(additionalDocuments);
        }
    }

    private void fillDocumentValue(TransshipmentAct entity,
                                   TransshipmentActUploadDto dto,
                                   BigDecimal conversionRate) {
        if (entity.getOperation() == Operation.DISPATCH && StringUtils.hasText(dto.getLoadingAmountTotal())) {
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

    private void fillCustomsCargoDeclaration(Operation operation,
                                             ProcessingPosition position,
                                             TransshipmentActUploadDto dto,
                                             Shipment shipment) {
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

    private Collection<TransshipmentAct> findExistedActs(Operation operation,
                                                         String shipmentCode,
                                                         ShipmentCondition shipmentCondition,
                                                         TransshipmentActType actType,
                                                         RouteNode transshipmentPoint,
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
                null,
                null);
    }

    private Collection<TransshipmentAct> findExistedActs(Operation operation,
                                                         String shipmentCode,
                                                         ShipmentCondition shipmentCondition,
                                                         TransshipmentActType actType,
                                                         RouteNode transshipmentPoint,
                                                         LocalDate dateTill,
                                                         Boolean onlyFirstTransportLeg,
                                                         String vehicleNumber,
                                                         LocalDate actDate,
                                                         String number,
                                                         Boolean onlyActive) {
        return transshipmentActs.getActs(
                TransshipmentActSearchCriteria.builder()
                        .number(number)
                        .actDate(actDate)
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
                        .vehicleNumber(vehicleNumber)
                        .onlyActive(onlyActive)
                        .build());
    }

    private void checkExistedAct(Collection<TransshipmentAct> existedActs,
                                 TransshipmentAct transshipmentAct,
                                 Builder<TransshipmentAct> status,
                                 TransshipmentActSaved actSaved) {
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
            actSaved.setAction(Action.UPDATE);
        } else {
            actSaved.setAction(Action.CREATE);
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
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    private static class ProcessingPosition {
        @Getter
        @EqualsAndHashCode.Include
        final UUID dtoId;
        @Setter
        @Getter(AccessLevel.PRIVATE)
        @EqualsAndHashCode.Include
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
