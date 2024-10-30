package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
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
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import com.icicall.lukoil.superproject.web.cargomovement.TransshipmentActPositionCopyStrategy;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActPositionSaved;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActSaved;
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
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE;
import static com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType.LOADING_ORDER;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_UP_TO_DATE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.DUPLICATES_FOUND;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NOT_ENOUGH_VOLUME_BY_CCD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NO_NOMINATION_FOR_CARGO_INSPECTION;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TRANSSHIPMENT_ACTS_UPDATES_DISABLED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActPositionsFifoMerging implements TransshipmentActDataMerging {
    //TODO: move to web
    ResourceBundle filesImporterMessagesBundle;
    TransshipmentActService transshipmentActService;
    TankerloadService tankerloadService;
    TransshipmentActBuilder transshipmentActBuilder;
    InspectorPermissionsService inspectorPermissionsService;
    TransportHubService transportHubService;
    TransshipmentActPositionCopyStrategy transshipmentActPositionCopyStrategy;

    @Override
    public void merge(UploadAct uploadAct,
                      List<PreprocessedPositionWrapper> preprocessedPositions,
                      String userCompanyId,
                      String userName) {
        if (uploadAct.getOperation() == Operation.RECEIPT) {
            throw new UnsupportedOperationException("Receipt by FIFO is not implemented yet");
        }

        validateUploadData(uploadAct);

        boolean hasErrors = uploadAct.getSaved()
                .stream()
                .anyMatch(TransshipmentActSaved::isImportFailed);
        if (hasErrors) {
            uploadAct.allFailed();
            return;
        }

        ConvertedData convertedData = uploadAct.getSource()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Empty uploads"));
        UploadResult.Builder<TransshipmentActDto> status = UploadResult.builder();

        val loadingAmountField = convertedData.getActPositionAmount(uploadAct.getOperation());
        if (loadingAmountField.isEmpty()) {

            TransshipmentActSaved saved = transshipmentActBuilder.build(uploadAct, convertedData);
            saved.getImportStatusBuilder()
                    .addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                            loadingAmountField.getFieldName(),
                            null,
                            filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            uploadAct.failed(convertedData.getDto().getId());
            return;
        }

        Optional<RouteNodeDto> foundTransshipmentPoint = preprocessedPositions.stream()
                .map(PreprocessedPositionWrapper::getPosition)
                .map(TransshipmentActPositionDto::getPreviousTransshipmentAct)
                .map(TransshipmentActDto::getTransshipmentPoint)
                .filter(Objects::nonNull)
                .findFirst();
        //TODO: get rid
        if (foundTransshipmentPoint.isEmpty()) {
            TransshipmentActSaved saved = transshipmentActBuilder.build(uploadAct, convertedData);
            saved.getImportStatusBuilder()
                    .addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                            "transshipmentPoint",
                            null,
                            filesImporterMessagesBundle.getString(REQUIRED_FIELD));
            uploadAct.failed(convertedData.getDto().getId());
            return;
        }

        final UomDto tonUom = convertedData.getTonUom();
        final UomDto uom = convertedData.getUom();
        final BigDecimal conversionRate = UomUtils.getConversionRate(uom.getCode(), tonUom.getCode());
        final Remain remain = new Remain(loadingAmountField.getValue());
        Set<UUID> remainsFailedActs = new HashSet<>();
        final RouteNodeDto transshipmentPoint = transportHubService.findTransshipmentUnitFor(
                    foundTransshipmentPoint.get(), convertedData.getLoadingShipmentCondition().getCode(), OIL_PRODUCT)
                .orElseGet(foundTransshipmentPoint::get);

        buildProcessingPositions(uploadAct,
                preprocessedPositions,
                convertedData,
                transshipmentPoint,
                remain,
                remainsFailedActs,
                userName,
                userCompanyId);

        if (remain.isContinueSelection() || !remainsFailedActs.isEmpty()) {
            String messageDetails = format(filesImporterMessagesBundle.getString("formattedShipmentDataWithCcd"),
                    extractField(convertedData.getDto(), TransshipmentActUploadDto::getLineNumber),
                    extractField(convertedData.getDto(), TransshipmentActUploadDto::getLoadingActNumber),
                    extractField(convertedData.getDto(), TransshipmentActUploadDto::getLoadingActDate),
                    extractField(convertedData.getDto(), TransshipmentActUploadDto::getCustomsCargoDeclaration));

            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    Fields.customsCargoDeclaration,
                    extractField(convertedData.getDto(), TransshipmentActUploadDto::getCustomsCargoDeclaration),
                    format(filesImporterMessagesBundle.getString(AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED),
                            convertedData.getDto().getVehicleNumber(), messageDetails));
            uploadAct.allFailed();
        } else {
            uploadAct.getSaved()
                    .forEach(saved -> {
                        processAct(saved,
                                convertedData,
                                tonUom,
                                conversionRate);
                        if (!saved.isImportFailed()) {
                            uploadAct.addUpdatedAct(saved.getId(), saved.getTransshipmentAct());
                        }
                    });
        }
    }

    private void validateUploadData(UploadAct uploadAct) {
        final Set<ConvertedData> verifier = new HashSet<>();
        UploadResult.Builder<TransshipmentActDto> status = null;

        for (ConvertedData convertedData : uploadAct.getSource()) {
            if (isDuplicate(convertedData, verifier)) {
                if (status == null) {
                    TransshipmentActSaved saved = transshipmentActBuilder.build(uploadAct);
                    saved.addPosition(TransshipmentActPositionSaved.empty());
                    uploadAct.addSaved(saved);
                    status = saved.getImportStatusBuilder();
                }

                final TransshipmentActUploadDto dto = convertedData.getDto();

                String messageDetails = format(
                        filesImporterMessagesBundle.getString("formattedShipmentDataWithCcd"),
                        extractField(dto, TransshipmentActUploadDto::getLineNumber),
                        extractField(dto, TransshipmentActUploadDto::getLoadingActNumber),
                        extractField(dto, TransshipmentActUploadDto::getLoadingActDate),
                        extractField(dto, TransshipmentActUploadDto::getCustomsCargoDeclaration));

                status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                        format(filesImporterMessagesBundle.getString(DUPLICATES_FOUND), messageDetails));
            }
        }
    }

    private boolean isDuplicate(ConvertedData convertedData, Set<ConvertedData> verifier) {
        val dto = convertedData.getDto();

        boolean duplicate = verifier.stream()
                .map(ConvertedData::getDto)
                .anyMatch(d -> d.isDuplicate(dto));

        if (!duplicate) {
            verifier.add(convertedData);
        }

        return duplicate;
    }

    private void buildProcessingPositions(UploadAct uploadAct,
                                          List<PreprocessedPositionWrapper> preprocessedPositions,
                                          ConvertedData convertedData,
                                          RouteNodeDto transshipmentPoint,
                                          Remain remainAmount,
                                          Set<UUID> remainsFailedActs,
                                          String userName,
                                          String userCompanyId) {
        TransshipmentActSaved saved = transshipmentActBuilder.build(uploadAct, convertedData);
        TransshipmentActDto entity = saved.getTransshipmentAct();

        entity.setTransshipmentPoint(transshipmentPoint);

        String customsCargoDeclaration = convertedData.getCustomsCargoDeclaration();

        Collection<TransshipmentActDto> foundExistedActs = findExistedActs(entity.getOperation(),
                entity.getShipmentCondition(),
                entity.getActType(),
                entity.getTransshipmentPoint(),
                entity.getVehicleNumber(),
                entity.getDate(),
                entity.getNumber());

        Collections.sort(preprocessedPositions);

        List<UUID> shipmentsIdForPermissionCheck = new ArrayList<>();
        List<UUID> producersIdForPermissionCheck = new ArrayList<>();

        MaterialTechnicalResourceNodeDto materialForPermissionCheck =
                getMaterialFromPreprocessedPositions(preprocessedPositions);

        fillShipmentsAndProducersForPermissionCheckFromWrapper(
                shipmentsIdForPermissionCheck,
                producersIdForPermissionCheck,
                preprocessedPositions);

        if (!foundExistedActs.isEmpty()) {
            foundExistedActs.forEach(found -> {
                if (remainAmount.isContinueSelection()) {
                    updateExistedAct(found,
                            uploadAct,
                            preprocessedPositions,
                            convertedData,
                            remainAmount,
                            remainsFailedActs,
                            customsCargoDeclaration,
                            userName,
                            userCompanyId);
                }
            });
        }
        while (remainAmount.isContinueSelection()) {
            createAct(uploadAct,
                    transshipmentActBuilder.build(uploadAct, convertedData),
                    preprocessedPositions,
                    convertedData,
                    transshipmentPoint,
                    remainAmount,
                    remainsFailedActs,
                    customsCargoDeclaration,
                    userName,
                    userCompanyId,
                    shipmentsIdForPermissionCheck,
                    producersIdForPermissionCheck,
                    materialForPermissionCheck);
        }
    }

    private void updateExistedAct(TransshipmentActDto entity,
                                  UploadAct uploadAct,
                                  List<PreprocessedPositionWrapper> preprocessedPositions,
                                  ConvertedData convertedData,
                                  Remain remainAmount,
                                  Set<UUID> remainsFailedActs,
                                  String customsCargoDeclaration,
                                  String userName,
                                  String userCompanyId) {
        TransshipmentActSaved saved = new TransshipmentActSaved(entity);
        saved.setAction(Action.UPDATE);
        UploadResult.Builder<TransshipmentActDto> status = saved.getImportStatusBuilder();
        final boolean enabledUpdates = convertedData.isEnabledUpdates(Operation.DISPATCH);

        BigDecimal loadingAmount = remainAmount.getValue();

        boolean actApproved = entity.getApprovalStatus() != null
                && entity.getApprovalStatus() == ApprovalStatus.APPROVED;

        if (actApproved) {
            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    Fields.loadingActNumber,
                    entity.getNumber(),
                    format(filesImporterMessagesBundle.getString(ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT),
                            entity.getNumber(),
                            entity.getDate(),
                            entity.getId()));
            uploadAct.failed(convertedData.getDto().getId());
            saved.addPosition(TransshipmentActPositionSaved.empty());
            remainAmount.setContinueSelection(false);
        } else if (!enabledUpdates) {
            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    Fields.loadingActNumber,
                    entity.getNumber(),
                    filesImporterMessagesBundle.getString(TRANSSHIPMENT_ACTS_UPDATES_DISABLED));
            uploadAct.failed(convertedData.getDto().getId());
            saved.addPosition(TransshipmentActPositionSaved.empty());
            remainAmount.setContinueSelection(false);
        } else {
            // Обновляем акт в случае если он еще не утвержден
            // Получение существующих позиций акта
            // Копирование с проставлением нового id используется для предотвращения проблем с идентификацией сущности.
            List<PreprocessedPositionWrapper> existedPositions = entity.getPositions()
                    .stream()
                    .filter(pos -> !pos.isDeleted())
                    .map(transshipmentActPositionCopyStrategy::copyAsNew)
                    .map(ep -> {
                        // В случае если существующая позиция не имеет предыдущего плеча
                        // - проставляем ей заглушку и оборачиваем ее признаком излишка
                        if (ep.getPreviousTransshipmentAct() == null) {
                            ep.setPreviousTransshipmentAct(
                                    buildPreviousActFromSurplus(ep.getInventoryPositionSurplus()));
                            return new PreprocessedPositionWrapper(ep, true);
                        }
                        return new PreprocessedPositionWrapper(ep);
                    })
                    .collect(Collectors.toCollection(ArrayList::new));

            BigDecimal total = getTotal(existedPositions.stream()
                    .map(PreprocessedPositionWrapper::getPosition)
                    .collect(Collectors.toList()));

            if (total.compareTo(loadingAmount) == 0) {
                status.addInfo(filesImporterMessagesBundle.getString(ALREADY_UP_TO_DATE));

                for (PreprocessedPositionWrapper positionWrapper : existedPositions) {
                    TransshipmentActPositionDto position = positionWrapper.getPosition();

                    // В случае излишка обнуляем акт предыдущего плеча, т.к. он использовался
                    // как заглушка для корректной сортировки позиций при распределении по FIFO
                    if (positionWrapper.isBasedOnSurplus()) {
                        position.setPreviousTransshipmentAct(null);
                    }

                    saved.addPosition(new TransshipmentActPositionSaved(position,
                            customsCargoDeclaration,
                            position.getPreviousTransshipmentAct()));
                }
                remainAmount.setValue(BigDecimal.ZERO);
                remainAmount.setContinueSelection(false);
            } else {
                // Обновляем в случае если текущий объем не равен подбираемому
                Collections.sort(existedPositions);

                List<PreprocessedPositionWrapper> updatedPositions = new ArrayList<>();

                // Пытаемся распределить по акту его текущие позиции
                for (PreprocessedPositionWrapper positionWrapper : existedPositions) {
                    TransshipmentActPositionDto position = positionWrapper.getPosition();
                    BigDecimal positionAmount = position.getAmount().getValue();

                    if (positionWrapper.isBasedOnSurplus()) {
                        var correspondingSurplusOpt = findCorrespondingSurplus(preprocessedPositions, positionWrapper);

                        // Если существует соответствующая позиция излишка из подбираемых:
                        // проставляем объем существующей += объем соответствующей
                        // и удаляем соответствующую позицию из списка подбираемых
                        if (correspondingSurplusOpt.isPresent()) {
                            var correspondingSurplus = correspondingSurplusOpt.get();

                            positionAmount = positionAmount.add(
                                    correspondingSurplus.getPosition().getAmount().getValue());
                            UomDto positionUom = position.getAmount().getUom();

                            position.setAmount(buildAmount(positionAmount, positionUom));
                            preprocessedPositions.remove(correspondingSurplus);
                        }
                    }

                    if (loadingAmount.compareTo(positionAmount) >= 0) {
                        updatedPositions.add(positionWrapper);
                        loadingAmount = loadingAmount.subtract(positionAmount);
                    } else {
                        if (loadingAmount.signum() > 0) {

                            // В случае если попался излишек - его можно распределить только полностью
                            if (positionWrapper.isBasedOnSurplus()) {
                                continue;
                            }

                            TransshipmentActPositionDto remain = copyPosition(position);
                            remain.setAmount(buildAmount(loadingAmount, position.getAmount().getUom()));

                            updatedPositions.add(new PreprocessedPositionWrapper(remain));

                            position.setAmount(
                                    buildAmount(positionAmount.subtract(loadingAmount), position.getAmount().getUom()));
                            position.setId(UUID.randomUUID());
                            loadingAmount = BigDecimal.ZERO;
                            remainAmount.setValue(loadingAmount);
                            remainAmount.setContinueSelection(false);
                        }
                        break;
                    }
                }
                existedPositions.removeAll(updatedPositions);

                // Если текущие позиции существуют, пытаемся их сопоставить со свободными
                // Если сопоставились - добавляем объем существующей к свободной
                // Если не сопоставились - добавляем существующую как отдельную позицию
                if (!existedPositions.isEmpty()) {
                    existedPositions.forEach(epw -> {
                        TransshipmentActPositionDto ep = epw.getPosition();

                        TransshipmentActPositionDto preprocessedPosition = preprocessedPositions.stream()
                                .map(PreprocessedPositionWrapper::getPosition)
                                .filter(p -> epw.isBasedOnSurplus()
                                        || Objects.equals(
                                                p.getCustomsCargoDeclaration(),
                                                extractField(ep.getShipment(), ShipmentDto::getCcd)))
                                .filter(p -> Objects.equals(
                                        extractField(p.getPreviousTransshipmentAct(), TransshipmentActDto::getId),
                                        extractField(p.getPreviousTransshipmentAct(), TransshipmentActDto::getId)))
                                .filter(p -> Objects.equals(p.getShipment(), ep.getShipment())
                                        || Objects.equals(
                                                p.getInventoryPositionSurplus(),
                                                ep.getInventoryPositionSurplus()))
                                .findFirst()
                                .orElse(null);

                        if (preprocessedPosition != null) {
                            BigDecimal preprocessedPositionValue = preprocessedPosition.getAmount().getValue();

                            preprocessedPosition.setAmount(
                                    buildAmount(preprocessedPositionValue.add(ep.getAmount().getValue()),
                                            preprocessedPosition.getAmount().getUom()));
                        } else {
                            preprocessedPositions.add(new PreprocessedPositionWrapper(ep, epw.isBasedOnSurplus()));
                        }
                    });
                    Collections.sort(preprocessedPositions);
                }

                if (loadingAmount.signum() > 0) {
                    for (PreprocessedPositionWrapper positionWrapper : preprocessedPositions) {
                        TransshipmentActPositionDto position = positionWrapper.getPosition();

                        if (isPositionDateValid(position, entity)
                                && position.getPreviousTransshipmentAct()
                                .getMaterial().equals(entity.getMaterial())) {
                            BigDecimal positionAmount = position.getAmount().getValue();

                            if (loadingAmount.compareTo(positionAmount) >= 0) {
                                updatedPositions.add(positionWrapper);
                                loadingAmount = loadingAmount.subtract(positionAmount);
                            } else {
                                if (loadingAmount.signum() > 0) {

                                    // В случае если попался излишек - его можно распределить только полностью
                                    if (positionWrapper.isBasedOnSurplus()) {
                                        continue;
                                    }

                                    TransshipmentActPositionDto remain = copyPosition(position);
                                    remain.setAmount(buildAmount(loadingAmount, position.getAmount().getUom()));

                                    updatedPositions.add(new PreprocessedPositionWrapper(remain));

                                    position.setAmount(
                                            buildAmount(positionAmount.subtract(loadingAmount),
                                                    position.getAmount().getUom()));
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

                boolean presentedValidActPositions = isPresentedValidActPositions(preprocessedPositions, entity);
                boolean presentedValidSurplusPositions = isPresentedValidSurplusPositions(preprocessedPositions,
                        loadingAmount, entity);

                // В случае, если масса не подобрана полностью
                // и не существует позиций актов к подбору
                // и не существует позиций излишка, которые можно полностью подобрать - формируем сообщение об ошибке
                if (loadingAmount.signum() > 0
                        && !presentedValidActPositions
                        && !presentedValidSurplusPositions) {

                    status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                            Fields.customsCargoDeclaration,
                            customsCargoDeclaration,
                            format(filesImporterMessagesBundle.getString(NOT_ENOUGH_VOLUME_BY_CCD),
                                    customsCargoDeclaration,
                                    extractVehicleNumbers(updatedPositions)));
                    remainsFailedActs.add(entity.getId());
                    uploadAct.failed(convertedData.getDto().getId());
                    saved.addPosition(TransshipmentActPositionSaved.empty());
                    remainAmount.setContinueSelection(false);
                    remainAmount.setValue(loadingAmount);
                } else {
                    String message =
                            filesImporterMessagesBundle.getString(UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT);
                    status.addInfo(
                            format(message, entity.getNumber(), entity.getDate(), entity.getId()));

                    for (PreprocessedPositionWrapper positionWrapper : updatedPositions) {
                        TransshipmentActPositionDto position = positionWrapper.getPosition();

                        // В случае излишка обнуляем акт предыдущего плеча, т.к. он использовался
                        // как заглушка для корректной сортировки позиций при распределении по FIFO
                        if (positionWrapper.isBasedOnSurplus()) {
                            position.setPreviousTransshipmentAct(null);
                        }

                        saved.addPosition(new TransshipmentActPositionSaved(position,
                                customsCargoDeclaration,
                                position.getPreviousTransshipmentAct()));
                    }
                    remainAmount.setValue(loadingAmount);

                    // Продолжаем поиск только в случае если можно еще подобрать массу
                    // и (существуют позиции акта к распределению
                    //    или существуют позиции излишка с массой меньше, чем подбираемая)
                    boolean needToContinue = loadingAmount.signum() > 0
                            && (presentedValidActPositions || presentedValidSurplusPositions);
                    remainAmount.setContinueSelection(needToContinue);
                }
                entity.setPositions(updatedPositions.stream()
                        .map(PreprocessedPositionWrapper::getPosition)
                        .collect(Collectors.toList()));
            }
        }

        if (!checkActMatchForPermissions(entity, userCompanyId)) {
            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    Fields.loadingActNumber,
                    entity.getNumber(),
                    format(filesImporterMessagesBundle.getString(NO_NOMINATION_FOR_CARGO_INSPECTION),
                            userName));
            uploadAct.markedInspectorPermissionViolation();
            uploadAct.failed(convertedData.getDto().getId());
            remainAmount.setContinueSelection(false);
        }

        uploadAct.addSaved(saved);
    }

    private void createAct(UploadAct uploadAct,
                           TransshipmentActSaved saved,
                           List<PreprocessedPositionWrapper> preprocessedPositions,
                           ConvertedData convertedData,
                           RouteNodeDto transshipmentPoint,
                           Remain remainAmount,
                           Set<UUID> remainsFailedActs,
                           String customsCargoDeclaration,
                           String userName,
                           String userCompanyId,
                           List<UUID> shipmentsIdForPermissionCheck,
                           List<UUID> producersIdForPermissionCheck,
                           MaterialTechnicalResourceNodeDto materialForPermissionCheck) {
        TransshipmentActDto entity = saved.getTransshipmentAct();
        saved.setAction(Action.CREATE);
        UploadResult.Builder<TransshipmentActDto> status = saved.getImportStatusBuilder();
        BigDecimal loadingAmount = remainAmount.getValue();
        List<PreprocessedPositionWrapper> updatedPositions = new ArrayList<>();

        entity.setTransshipmentPoint(transshipmentPoint);

        for (PreprocessedPositionWrapper positionWrapper : preprocessedPositions) {
            TransshipmentActPositionDto position = positionWrapper.getPosition();

            // Если позиция валидная - обрабатываем ее
            if (isPositionDateValid(position, entity)
                    && (entity.getMaterial() == null
                        || position.getPreviousTransshipmentAct().getMaterial().equals(entity.getMaterial()))) {

                if (entity.getMaterial() == null) {
                    entity.setMaterial(position.getPreviousTransshipmentAct().getMaterial());
                }

                BigDecimal positionAmount = position.getAmount().getValue();

                if (loadingAmount.compareTo(positionAmount) >= 0) {
                    updatedPositions.add(positionWrapper);
                    loadingAmount = loadingAmount.subtract(positionAmount);
                } else {
                    if (loadingAmount.signum() > 0) {

                        // В случае если попался излишек - его можно распределить только полностью
                        if (positionWrapper.isBasedOnSurplus()) {
                            continue;
                        }

                        TransshipmentActPositionDto remain = copyPosition(position);
                        remain.setAmount(buildAmount(loadingAmount, position.getAmount().getUom()));

                        updatedPositions.add(new PreprocessedPositionWrapper(remain));

                        position.setAmount(
                                buildAmount(positionAmount.subtract(loadingAmount), position.getAmount().getUom()));
                        position.setId(UUID.randomUUID());
                        loadingAmount = BigDecimal.ZERO;
                        remainAmount.setValue(loadingAmount);
                        remainAmount.setContinueSelection(false);
                    }
                    break;
                }
            }
        }

        // Убираем из списка подбираемых позиций те, которе уже подобрали
        preprocessedPositions.removeAll(updatedPositions);

        boolean presentedValidActPositions = isPresentedValidActPositions(preprocessedPositions, entity);
        boolean presentedValidSurplusPositions = isPresentedValidSurplusPositions(preprocessedPositions,
                loadingAmount, entity);

        // В случае, если масса не подобрана полностью
        // и не существует позиций актов к подбору
        // и не существует позиций излишка, которые можно полностью подобрать - формируем сообщение об ошибке
        if (loadingAmount.signum() > 0
                && !presentedValidActPositions
                && !presentedValidSurplusPositions) {

            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    Fields.customsCargoDeclaration,
                    customsCargoDeclaration,
                    format(filesImporterMessagesBundle.getString(NOT_ENOUGH_VOLUME_BY_CCD),
                            customsCargoDeclaration,
                            extractVehicleNumbers(updatedPositions)));
            remainsFailedActs.add(entity.getId());
            uploadAct.failed(convertedData.getDto().getId());
            saved.addPosition(TransshipmentActPositionSaved.empty());
            remainAmount.setContinueSelection(false);
            remainAmount.setValue(loadingAmount);
        } else {
            for (PreprocessedPositionWrapper updatedPosition : updatedPositions) {
                TransshipmentActPositionDto position = updatedPosition.getPosition();

                // В случае излишка обнуляем акт предыдущего плеча, т.к. он использовался
                // как заглушка для корректной сортировки позиций при распределении по FIFO
                if (updatedPosition.isBasedOnSurplus()) {
                    position.setPreviousTransshipmentAct(null);
                }

                saved.addPosition(new TransshipmentActPositionSaved(position,
                        customsCargoDeclaration,
                        position.getPreviousTransshipmentAct()));
            }
            remainAmount.setValue(loadingAmount);

            // Продолжаем только в случае если можно еще подобрать массу
            // и (существуют позиции акта к распределению
            //    или существуют позиции излишка с массой меньше, чем подбираемая)
            boolean needToContinue = loadingAmount.signum() > 0
                    && (presentedValidActPositions || presentedValidSurplusPositions);
            remainAmount.setContinueSelection(needToContinue);
        }

        entity.setPositions(updatedPositions.stream()
                .map(PreprocessedPositionWrapper::getPosition)
                .collect(Collectors.toList()));

        boolean actMatchForPermission = checkActMatchForPermissions(
                entity,
                userCompanyId,
                shipmentsIdForPermissionCheck,
                producersIdForPermissionCheck,
                materialForPermissionCheck);

        if (!actMatchForPermission) {
            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    format(filesImporterMessagesBundle.getString(NO_NOMINATION_FOR_CARGO_INSPECTION),
                            userName));
            uploadAct.markedInspectorPermissionViolation();
            uploadAct.failed(convertedData.getDto().getId());
            remainAmount.setContinueSelection(false);
        }

        uploadAct.addSaved(saved);
    }

    /*
     * Приравниваем излишек инвентаризации к акту приема для корректной сортировки строк.
     */
    private TransshipmentActDto buildPreviousActFromSurplus(InventoryPositionDto inventoryPosition) {
        InventoryDto inventory = inventoryPosition.getInventory();

        return TransshipmentActDto.builder()
                .id(null)
                .number(String.format("%s (%s)", inventory.getNumber(), inventoryPosition.getNumber()))
                .date(inventory.getDate())
                .material(inventoryPosition.getMaterial())
                .build();
    }

    /*
     * Поиск соответствующего излишка в списке позиций к распределению.
     * Нужен при распределении существующих позиций для случая, когда существующий излишек подобран не полностью.
     */
    private Optional<PreprocessedPositionWrapper> findCorrespondingSurplus(
            List<PreprocessedPositionWrapper> preprocessed,
            PreprocessedPositionWrapper existed) {

        return preprocessed.stream()
                .filter(PreprocessedPositionWrapper::isBasedOnSurplus)
                .filter(pw -> pw.getPosition().getInventoryPositionSurplus()
                        .equals(existed.getPosition().getInventoryPositionSurplus()))
                .findFirst();
    }

    /*
     * Проверка, что дата позиции акта/излишка меньше либо равна дате формируемого акта.
     */
    private boolean isPositionDateValid(TransshipmentActPositionDto position, TransshipmentActDto transshipmentAct) {
        return !position.getPreviousTransshipmentAct().getDate().isAfter(transshipmentAct.getDate());
    }

    /*
     * Проверка, что среди подбираемых позиций существует позиция на основании акта приема.
     */
    private boolean isPresentedValidActPositions(List<PreprocessedPositionWrapper> preprocessedPositions,
                                                 TransshipmentActDto transshipmentAct) {
        return preprocessedPositions.stream()
                .filter(pw -> !pw.isBasedOnSurplus())
                .map(PreprocessedPositionWrapper::getPosition)
                .anyMatch(p -> isPositionDateValid(p, transshipmentAct));
    }

    /*
     * Проверка, что существует хотя бы одна нераспределенная позиция на основании излишка,
     * масса которой меньше либо равна общей массе к подбору
     */
    private boolean isPresentedValidSurplusPositions(List<PreprocessedPositionWrapper> preprocessedPositions,
                                                     BigDecimal loadingAmount,
                                                     TransshipmentActDto transshipmentAct) {
        return preprocessedPositions.stream()
                .anyMatch(p -> p.isBasedOnSurplus()
                        && p.getPosition().getAmount().getValue().compareTo(loadingAmount) <= 0
                        && isPositionDateValid(p.getPosition(), transshipmentAct));
    }

    private static String extractVehicleNumbers(List<PreprocessedPositionWrapper> updatedPositions) {
        return updatedPositions.stream()
                .map(PreprocessedPositionWrapper::getPosition)
                .map(TransshipmentActPositionDto::getShipment)
                .filter(Objects::nonNull)
                .map(ShipmentDto::getVehicleNumber)
                .collect(Collectors.joining(", "));
    }

    private BigDecimal getTotal(Collection<TransshipmentActPositionDto> positions) {
        return positions.stream()
                .map(TransshipmentActPositionDto::getAmount)
                .map(AmountDto::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private TransshipmentActPositionDto copyPosition(TransshipmentActPositionDto source) {
        return TransshipmentActPositionDto.builder()
                .id(source.getId())
                .transshipmentAct(source.getTransshipmentAct())
                .previousTransshipmentAct(source.getPreviousTransshipmentAct())
                .shipment(source.getShipment())
                .containerNumber(source.getContainerNumber())
                .planBatch(source.getPlanBatch())
                .tankerloadPosition(source.getTankerloadPosition())
                .routeChangeIndicator(source.getRouteChangeIndicator())
                .inventorySurplus(source.getInventorySurplus())
                .inventoryPositionSurplus(source.getInventoryPositionSurplus())
                .customsCargoDeclaration(source.getCustomsCargoDeclaration())
                .build();
    }

    private void processAct(TransshipmentActSaved saved,
                            ConvertedData convertedData,
                            UomDto tonUom,
                            BigDecimal conversionRate) {
        TransshipmentActDto entity = saved.getTransshipmentAct();

        BigDecimal amount = getTotal(entity.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .collect(Collectors.toList()));

        entity.setAmount(buildAmount(amount, tonUom));

        entity.getPositions().forEach(p -> p.setTransshipmentAct(entity));

        if (entity.getApprovalStatus() == null) {
            entity.setApprovalStatus(ApprovalStatus.DRAFT);
            entity.setApprovalStatusTimestamp(Instant.now());
        }

        fillCustomsCargoDeclaration(entity, convertedData.getCustomsCargoDeclaration());
        fillTankerloadPosition(entity);
        fillDocumentValue(entity, convertedData.getDto().getLoadingAmountTotal(), conversionRate);
        fillAdditionalDocuments(entity, convertedData);
    }

    private void fillCustomsCargoDeclaration(TransshipmentActDto entity, String customsCargoDeclaration) {
        entity.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .forEach(pos -> pos.setCustomsCargoDeclaration(customsCargoDeclaration));
    }

    private void fillTankerloadPosition(TransshipmentActDto entity) {
        if (entity.getOperation() == Operation.DISPATCH && SEA.equals(entity.getShipmentCondition().getCode())) {
            tankerloadService.findTankerloadPosition(entity)
                    .ifPresent(tp -> entity.getPositions()
                            .stream()
                            .filter(p -> !p.isDeleted())
                            .forEach(pos -> pos.setTankerloadPosition(tp)));
        }
    }

    private void fillAdditionalDocuments(TransshipmentActDto entity, ConvertedData convertedData) {
        if (entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())) {
            if (convertedData.getCargoManifestStampDate() != null) {
                //TODO: refactor WITHOUT_NUMBER storage!
                AdditionalDocumentDto cargoManifestStampDate = buildAdditionalDocument(CARGO_MANIFEST_STAMP_DATE,
                        Constants.WITHOUT_NUMBER,
                        convertedData.getCargoManifestStampDate(),
                        convertedData.getCargoManifestStampDate());
                addAdditionalDocumentsToAct(entity, CARGO_MANIFEST_STAMP_DATE, List.of(cargoManifestStampDate));
            }

            if (convertedData.getLoadingOrderDate() != null
                    && StringUtils.hasText(convertedData.getLoadingOrderNumber())) {
                AdditionalDocumentDto loadingOrder = buildAdditionalDocument(LOADING_ORDER,
                        convertedData.getLoadingOrderNumber(),
                        convertedData.getLoadingOrderDate(),
                        convertedData.getLoadingOrderDate());
                addAdditionalDocumentsToAct(entity, LOADING_ORDER, List.of(loadingOrder));
            }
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

    private void addAdditionalDocumentsToAct(TransshipmentActDto entity,
                                             AdditionalDocumentType documentType,
                                             Collection<AdditionalDocumentDto> additionalDocuments) {
        if (!CollectionUtils.isEmpty(additionalDocuments)) {
            entity.getAdditionalDocuments()
                    .removeIf(d -> d.getType() == documentType);

            entity.getAdditionalDocuments()
                    .addAll(additionalDocuments);
        }
    }

    private void fillDocumentValue(TransshipmentActDto entity,
                                   String loadingAmountTotal,
                                   BigDecimal conversionRate) {
        if (entity.getOperation() == Operation.DISPATCH && StringUtils.hasText(loadingAmountTotal)) {
            entity.setDocumentValue(
                    ConversionUtils.convertToExistBigDecimal(loadingAmountTotal).multiply(conversionRate));
        }
    }

    private boolean checkActMatchForPermissions(TransshipmentActDto entity,
                                                String userCompanyId) {
        return checkActMatchForPermissions(entity,
                userCompanyId,
                Collections.emptyList(),
                Collections.emptyList(),
                null);
    }

    private boolean checkActMatchForPermissions(TransshipmentActDto entity,
                                                String userCompanyId,
                                                List<UUID> shipmentsFromPreprocessedPositions,
                                                List<UUID> producersFromPreprocessedPositions,
                                                MaterialTechnicalResourceNodeDto materialFromPreprocessedPositions) {
        if (entity.getMaterial() == null && materialFromPreprocessedPositions == null) {
            return true;
        }

        List<UUID> shipmentsId = new ArrayList<>();
        List<UUID> producersId = new ArrayList<>();
        UUID materialId;

        if (entity.getMaterial() == null) {
            shipmentsId = shipmentsFromPreprocessedPositions;
            producersId = producersFromPreprocessedPositions;
            materialId = materialFromPreprocessedPositions.getId();
        } else {
            fillShipmentsAndProducersForPermissionCheck(
                    shipmentsId,
                    producersId,
                    new ArrayList<>(entity.getPositions()));
            materialId = entity.getMaterial().getId();
        }

        return inspectorPermissionsService.isActMatchForPermissions(
                extractField(entity.getDestinationPoint(), RouteNodeDto::getId),
                entity.getDate(),
                materialId,
                entity.getCargoType(),
                producersId,
                shipmentsId,
                userCompanyId);
    }

    private void fillShipmentsAndProducersForPermissionCheckFromWrapper(List<UUID> shipmentsId,
                                                             List<UUID> producersId,
                                                             List<PreprocessedPositionWrapper> wrappedPositions) {
        List<TransshipmentActPositionDto> positions = wrappedPositions.stream()
                .map(PreprocessedPositionWrapper::getPosition)
                .collect(Collectors.toList());

        fillShipmentsAndProducersForPermissionCheck(shipmentsId, producersId, positions);
    }

    private void fillShipmentsAndProducersForPermissionCheck(List<UUID> shipmentsId,
                                                                List<UUID> producersId,
                                                                List<TransshipmentActPositionDto> positions) {
        positions.stream()
                .forEach(pos -> {
                    if (pos.getShipment() != null) {
                        shipmentsId.add(pos.getShipment().getId());
                        producersId.add(pos.getShipment().getRefinery().getId());
                    } else if (pos.getInventoryPositionSurplus() != null) {
                        producersId.add(pos.getInventoryPositionSurplus().getRefinery().getId());
                    }
                });
    }

    private MaterialTechnicalResourceNodeDto getMaterialFromPreprocessedPositions(
            List<PreprocessedPositionWrapper> preprocessedPositions) {
        if (preprocessedPositions.isEmpty()) {
            return null;
        }

        return preprocessedPositions.stream()
                .map(PreprocessedPositionWrapper::getPosition)
                .findFirst()
                .get()
                .getPreviousTransshipmentAct()
                .getMaterial();
    }

    private Collection<TransshipmentActDto> findExistedActs(Operation operation,
                                                            ShipmentConditionDto shipmentCondition,
                                                            TransshipmentActTypeDto actType,
                                                            RouteNodeDto transshipmentPoint,
                                                            String vehicleNumber,
                                                            LocalDate actDate,
                                                            String number) {
        return transshipmentActService.getActs(
                TransshipmentActSearchCriteria.builder()
                        .number(number)
                        .actDate(actDate)
                        .operation(operation)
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
                        .vehicleNumber(vehicleNumber)
                        .onlyActive(true)
                        .build());
    }

    private AmountDto buildAmount(BigDecimal value, UomDto uom) {
        return AmountDto.builder()
                .value(value)
                .uom(uom)
                .build();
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
