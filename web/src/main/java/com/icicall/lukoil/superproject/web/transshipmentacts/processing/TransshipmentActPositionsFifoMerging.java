package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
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
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.UploadAct.TransshipmentActPositionSaved;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.UploadAct.TransshipmentActSaved;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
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
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NOT_ENOUGH_ACT_VOLUME;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NOT_ENOUGH_VOLUME_BY_CCD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NO_NOMINATION_FOR_CARGO_INSPECTION;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT;
import static java.text.MessageFormat.format;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActPositionsFifoMerging implements TransshipmentActDataMerging {
    //TODO: move to web
    ResourceBundle filesImporterMessagesBundle;
    TransshipmentActs transshipmentActs;
    TankerloadService tankerloadService;
    TransshipmentActBuilder transshipmentActBuilder;
    InspectorPermissionsService inspectorPermissionsService;

    @Override
    public void merge(UploadAct uploadAct,
                      List<TransshipmentActPosition> preprocessedPositions,
                      String userCompanyId,
                      String userName) {
        if (uploadAct.getOperation() == Operation.RECEIPT) {
            throw new UnsupportedOperationException("Receipt by FIFO is not implemented yet");
        }
        TransshipmentActData transshipmentActData = uploadAct.getTransshipmentActData()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));
        Status.Builder<TransshipmentAct> status = Status.builder();

        val loadingAmountField = transshipmentActData.getActPositionAmount(uploadAct.getOperation());
        if (loadingAmountField.isEmpty()) {

            TransshipmentActSaved saved = transshipmentActBuilder.merge(uploadAct, transshipmentActData);
            saved.getImportStatusBuilder()
                    .addValidationError(
                            loadingAmountField.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            uploadAct.failed(transshipmentActData.getDto().getId());
            uploadAct.setImportStatus(saved.getImportStatus());
            return;
        }

        final Uom tonUom = transshipmentActData.getTonUom();
        final Uom uom = transshipmentActData.getUom();
        final BigDecimal conversionRate = UomUtils.getConversionRate(uom.getCode(), tonUom.getCode());
        final Remain remain = new Remain(loadingAmountField.getValue());
        Set<UUID> remainsFailedActs = new HashSet<>();

        buildProcessingPositions(uploadAct, preprocessedPositions, transshipmentActData, remain, remainsFailedActs);

        if (remain.isContinueSelection() || !remainsFailedActs.isEmpty()) {
            status.addValidationError(Fields.customsCargoDeclaration,
                    filesImporterMessagesBundle.getString(NOT_ENOUGH_ACT_VOLUME));
            uploadAct.allFailed();
        } else {
            uploadAct.getSaved()
                    .forEach(saved -> {
                        processAct(saved,
                                uploadAct,
                                transshipmentActData,
                                tonUom,
                                conversionRate,
                                userCompanyId,
                                userName);
                        if (!saved.isImportFailed()) {
                            uploadAct.addUpdatedAct(saved.getId(), saved.getTransshipmentAct());
                        }
                    });
        }

        uploadAct.setImportStatus(status.build());
    }

    private void buildProcessingPositions(UploadAct uploadAct,
                                          List<TransshipmentActPosition> preprocessedPositions,
                                          TransshipmentActData transshipmentActData,
                                          Remain remainAmount,
                                          Set<UUID> remainsFailedActs) {
        TransshipmentActSaved saved = transshipmentActBuilder.merge(uploadAct, transshipmentActData);
        TransshipmentAct entity = saved.getTransshipmentAct();

        String customsCargoDeclaration = transshipmentActData.getCustomsCargoDeclaration();

        Collection<TransshipmentAct> foundExistedActs = findExistedActs(entity.getOperation(),
                entity.getShipmentCondition(),
                entity.getActType(),
                entity.getTransshipmentPoint(),
                entity.getVehicleNumber(),
                entity.getDate(),
                entity.getNumber());

        preprocessedPositions.sort(getPositionFifoComparator());

        if (!foundExistedActs.isEmpty()) {
            foundExistedActs.forEach(found -> {
                if (remainAmount.isContinueSelection()) {
                    updateExistedAct(found,
                            uploadAct,
                            preprocessedPositions,
                            transshipmentActData,
                            remainAmount,
                            remainsFailedActs,
                            customsCargoDeclaration);
                }
            });
        }
        while (remainAmount.isContinueSelection()) {
            createAct(uploadAct,
                    transshipmentActBuilder.merge(uploadAct, transshipmentActData),
                    preprocessedPositions,
                    transshipmentActData,
                    remainAmount,
                    remainsFailedActs,
                    customsCargoDeclaration);
        }
    }

    private void updateExistedAct(TransshipmentAct entity,
                                  UploadAct uploadAct,
                                  List<TransshipmentActPosition> preprocessedPositions,
                                  TransshipmentActData transshipmentActData,
                                  Remain remainAmount,
                                  Set<UUID> remainsFailedActs,
                                  String customsCargoDeclaration) {
        TransshipmentActSaved saved = new TransshipmentActSaved(entity);
        saved.setAction(Action.UPDATE);
        Status.Builder<TransshipmentAct> status = saved.getImportStatusBuilder();

        BigDecimal loadingAmount = remainAmount.getValue();

        boolean actApproved = entity.getApproval() != null
                && entity.getApproval().getStatus() == Approval.Status.APPROVED;

        if (actApproved) {
            status.addValidationError(Fields.loadingActNumber,
                    format(filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                            entity.getNumber(),
                            entity.getDate(),
                            entity.getId()));
            uploadAct.failed(transshipmentActData.getDto().getId());
            saved.addPosition(TransshipmentActPositionSaved.empty());
            remainAmount.setContinueSelection(false);
        } else {
            List<TransshipmentActPosition> existedPositions = entity.getPositions()
                    .stream()
                    .filter(pos -> !pos.isDeleted())
                    .collect(Collectors.toCollection(ArrayList::new));

            BigDecimal total = getTotal(existedPositions);

            if (total.compareTo(loadingAmount) == 0) {
                status.addInfo(filesImporterMessagesBundle.getString(ALREADY_UP_TO_DATE));

                for (TransshipmentActPosition position : existedPositions) {
                    saved.addPosition(new TransshipmentActPositionSaved(position,
                            customsCargoDeclaration,
                            position.getPreviousTransshipmentAct()));
                }
                remainAmount.setValue(BigDecimal.ZERO);
                remainAmount.setContinueSelection(false);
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
                            remainAmount.setValue(loadingAmount);
                            remainAmount.setContinueSelection(false);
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
                        if (!position.getPreviousTransshipmentAct().getDate().isAfter(entity.getDate())
                                && position.getPreviousTransshipmentAct()
                                .getMaterial().equals(entity.getMaterial())) {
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
                                    remainAmount.setValue(loadingAmount);
                                    remainAmount.setContinueSelection(false);
                                }
                                break;
                            }
                        }
                    }

                    preprocessedPositions.removeAll(updatedPositions);
                }

                boolean preprocessedPositionsExist = isPreprocessedPositionsExist(preprocessedPositions, entity);

                if (loadingAmount.signum() > 0 && !preprocessedPositionsExist) {
                    String cars = updatedPositions.stream()
                            .map(TransshipmentActPosition::getShipment)
                            .filter(Objects::nonNull)
                            .map(Shipment::getVehicleNumber)
                            .collect(Collectors.joining(", "));
                    status.addValidationError(Fields.customsCargoDeclaration,
                            format(filesImporterMessagesBundle.getString(NOT_ENOUGH_VOLUME_BY_CCD),
                                    customsCargoDeclaration,
                                    cars));
                    remainsFailedActs.add(entity.getId());
                    uploadAct.failed(transshipmentActData.getDto().getId());
                    saved.addPosition(TransshipmentActPositionSaved.empty());
                    remainAmount.setContinueSelection(false);
                    remainAmount.setValue(loadingAmount);
                } else {
                    String message =
                            filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
                    status.addInfo(
                            format(message, entity.getNumber(), entity.getDate(), entity.getId()));

                    for (TransshipmentActPosition position : updatedPositions) {
                        saved.addPosition(new TransshipmentActPositionSaved(position,
                                customsCargoDeclaration,
                                position.getPreviousTransshipmentAct()));
                    }
                    remainAmount.setValue(loadingAmount);
                    remainAmount.setContinueSelection(
                            loadingAmount.signum() > 0 && preprocessedPositionsExist);
                }
                entity.setPositions(updatedPositions);
            }
        }
        uploadAct.addSaved(saved);
    }

    private void createAct(UploadAct uploadAct,
                           TransshipmentActSaved saved,
                           List<TransshipmentActPosition> preprocessedPositions,
                           TransshipmentActData transshipmentActData,
                           Remain remainAmount,
                           Set<UUID> remainsFailedActs,
                           String customsCargoDeclaration) {
        TransshipmentAct entity = saved.getTransshipmentAct();
        saved.setAction(Action.CREATE);
        Status.Builder<TransshipmentAct> status = saved.getImportStatusBuilder();
        BigDecimal loadingAmount = remainAmount.getValue();
        List<TransshipmentActPosition> updatedPositions = new ArrayList<>();

        for (TransshipmentActPosition position : preprocessedPositions) {
            if (!position.getPreviousTransshipmentAct().getDate().isAfter(entity.getDate())
                    && (entity.getMaterial() == null
                    || position.getPreviousTransshipmentAct().getMaterial().equals(entity.getMaterial()))) {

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
                        remainAmount.setValue(loadingAmount);
                        remainAmount.setContinueSelection(false);
                    }
                    break;
                }
            }
        }

        preprocessedPositions.removeAll(updatedPositions);

        boolean preprocessedPositionsExist = isPreprocessedPositionsExist(preprocessedPositions, entity);

        if (loadingAmount.signum() > 0 && !preprocessedPositionsExist) {
            String cars = updatedPositions.stream()
                    .map(TransshipmentActPosition::getShipment)
                    .filter(Objects::nonNull)
                    .map(Shipment::getVehicleNumber)
                    .collect(Collectors.joining(", "));
            status.addValidationError(Fields.customsCargoDeclaration,
                    format(filesImporterMessagesBundle.getString(NOT_ENOUGH_VOLUME_BY_CCD),
                            customsCargoDeclaration,
                            cars));
            remainsFailedActs.add(entity.getId());
            uploadAct.failed(transshipmentActData.getDto().getId());
            saved.addPosition(TransshipmentActPositionSaved.empty());
            remainAmount.setContinueSelection(false);
            remainAmount.setValue(loadingAmount);
        } else {
            for (TransshipmentActPosition position : updatedPositions) {
                saved.addPosition(new TransshipmentActPositionSaved(position,
                        customsCargoDeclaration,
                        position.getPreviousTransshipmentAct()));
            }
            remainAmount.setValue(loadingAmount);
            remainAmount.setContinueSelection(
                    loadingAmount.signum() > 0 && preprocessedPositionsExist);
        }

        entity.setPositions(updatedPositions);
        uploadAct.addSaved(saved);
    }

    private boolean isPreprocessedPositionsExist(List<TransshipmentActPosition> preprocessedPositions,
                                                 TransshipmentAct transshipmentAct) {
        return preprocessedPositions.stream()
                .anyMatch(p -> !p.getPreviousTransshipmentAct().getDate().isAfter(transshipmentAct.getDate()));
    }

    private BigDecimal getTotal(Collection<TransshipmentActPosition> positions) {
        return positions.stream()
                .map(TransshipmentActPosition::getAmount)
                .map(Amount::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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

    private void processAct(TransshipmentActSaved saved,
                            UploadAct uploadAct,
                            TransshipmentActData transshipmentActData,
                            Uom tonUom,
                            BigDecimal conversionRate,
                            String userCompanyId,
                            String userName) {
        TransshipmentAct entity = saved.getTransshipmentAct();

        BigDecimal amount = getTotal(entity.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .collect(Collectors.toList()));

        entity.setAmount(new Amount(amount, tonUom));

        entity.getPositions().forEach(p -> p.setTransshipmentAct(entity));

        boolean actMatchForPermissions
                = inspectorPermissionsService.isActMatchForPermissions(entity, userCompanyId);

        if (!actMatchForPermissions) {
            uploadAct.markedInspectorPermissionViolation();

            saved.getImportStatusBuilder()
                    .addValidationError(Status.Message.Scope.GLOBAL,
                            format(filesImporterMessagesBundle.getString(NO_NOMINATION_FOR_CARGO_INSPECTION),
                                    userName));

            return;
        }

        if (entity.getApproval() == null) {
            entity.setApproval(new Approval());
        }

        fillCustomsCargoDeclaration(entity, transshipmentActData.getCustomsCargoDeclaration());
        fillTankerloadPosition(entity);
        fillDocumentValue(entity, transshipmentActData.getDto().getLoadingAmountTotal(), conversionRate);
        fillAdditionalDocuments(entity, transshipmentActData);
    }

    private void fillCustomsCargoDeclaration(TransshipmentAct entity, String customsCargoDeclaration) {
        entity.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .forEach(pos -> pos.setCustomsCargoDeclaration(customsCargoDeclaration));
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
                && SEA.equals(entity.getShipmentCondition().getCode())) {
            if (transshipmentActData.getCargoManifestStampDate() != null) {
                //TODO: refactor WITHOUT_NUMBER storage!
                AdditionalDocument cargoManifestStampDate = buildAdditionalDocument(entity,
                        CARGO_MANIFEST_STAMP_DATE,
                        Constants.WITHOUT_NUMBER,
                        transshipmentActData.getCargoManifestStampDate(),
                        transshipmentActData.getCargoManifestStampDate());
                addAdditionalDocumentsToAct(entity, CARGO_MANIFEST_STAMP_DATE, List.of(cargoManifestStampDate));
            }

            if (transshipmentActData.getLoadingOrderDate() != null
                    && StringUtils.hasText(transshipmentActData.getLoadingOrderNumber())) {
                AdditionalDocument loadingOrder = buildAdditionalDocument(entity,
                        LOADING_ORDER,
                        transshipmentActData.getLoadingOrderNumber(),
                        transshipmentActData.getLoadingOrderDate(),
                        null);
                addAdditionalDocumentsToAct(entity, LOADING_ORDER, List.of(loadingOrder));
            }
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
                                   String loadingAmountTotal,
                                   BigDecimal conversionRate) {
        if (entity.getOperation() == Operation.DISPATCH && StringUtils.hasText(loadingAmountTotal)) {
            entity.setDocumentValue(
                    ConversionUtils.convertToExistBigDecimal(loadingAmountTotal).multiply(conversionRate));
        }
    }

    private Collection<TransshipmentAct> findExistedActs(Operation operation,
                                                         ShipmentCondition shipmentCondition,
                                                         TransshipmentActType actType,
                                                         RouteNode transshipmentPoint,
                                                         String vehicleNumber,
                                                         LocalDate actDate,
                                                         String number) {
        return transshipmentActs.getActs(
                TransshipmentActSearchCriteria.builder()
                        .number(number)
                        .actDate(actDate)
                        .operation(mapOperation(operation))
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
                        .onlyFirstTransportLeg(false)
                        .vehicleNumber(vehicleNumber)
                        .onlyActive(true)
                        .build());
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

    @Getter
    @Setter
    private static class Remain {
        BigDecimal value;
        boolean continueSelection = true;

        private Remain(BigDecimal value) {
            this.value = value;
        }
    }
}
