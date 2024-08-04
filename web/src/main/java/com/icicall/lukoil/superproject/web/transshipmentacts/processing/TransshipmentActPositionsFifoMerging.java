package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.utils.Constants;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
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
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType.LOADING_ORDER;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.ALREADY_UP_TO_DATE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.DUPLICATES_FOUND;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NOT_ENOUGH_VOLUME_BY_CCD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.NO_NOMINATION_FOR_CARGO_INSPECTION;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT;
import static java.text.MessageFormat.format;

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
    ProcessingPositionCopyStrategy processingPositionCopyStrategy;

    @Override
    public void merge(UploadAct uploadAct,
                      List<PreprocessedPositionWrapper> preprocessedPositions,
                      String userCompanyId,
                      String userName) {
        if (uploadAct.getOperation() == Operation.RECEIPT) {
            throw new UnsupportedOperationException("Receipt by FIFO is not implemented yet");
        }
        Set<TransshipmentActData> duplicates = new HashSet<>();

        for (TransshipmentActData data : uploadAct.transshipmentActData) {
            markDuplicate(duplicates, data);

            if (data.isDuplicate()) {
                String messageDetails = String.format("%s №%s (№%s от %s, ГТД %s)",
                        filesImporterMessagesBundle.getString("string"),
                        extractField(data.getDto(), TransshipmentActUploadDto::getLineNumber),
                        extractField(data.getDto(), TransshipmentActUploadDto::getLoadingActNumber),
                        extractField(data.getDto(), TransshipmentActUploadDto::getLoadingActDate),
                        extractField(data.getDto(), TransshipmentActUploadDto::getCustomsCargoDeclaration));

                TransshipmentActSaved saved = transshipmentActBuilder.merge(uploadAct, data);
                saved.getImportStatusBuilder().addValidationError(Status.Message.Scope.GLOBAL,
                        format(filesImporterMessagesBundle.getString(DUPLICATES_FOUND), messageDetails));
                uploadAct.failed(data.getDto().getId());
                uploadAct.addSaved(saved);
                uploadAct.setImportStatus(saved.getImportStatus());
                saved.addPosition(TransshipmentActPositionSaved.empty());
                return;
            }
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

        buildProcessingPositions(uploadAct,
                preprocessedPositions,
                transshipmentActData,
                remain,
                remainsFailedActs,
                userName,
                userCompanyId);

        if (remain.isContinueSelection() || !remainsFailedActs.isEmpty()) {
            String messageDetails = String.format("%s №%s (№%s от %s, ГТД %s)",
                    filesImporterMessagesBundle.getString("string"),
                    extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getLineNumber),
                    extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getLoadingActNumber),
                    extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getLoadingActDate),
                    extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getCustomsCargoDeclaration));
            status.addValidationError(Fields.customsCargoDeclaration,
                    format(filesImporterMessagesBundle.getString(AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED),
                            transshipmentActData.getDto().getVehicleNumber(), messageDetails));
            uploadAct.allFailed();
        } else {
            uploadAct.getSaved()
                    .forEach(saved -> {
                        processAct(saved,
                                transshipmentActData,
                                tonUom,
                                conversionRate);
                        if (!saved.isImportFailed()) {
                            uploadAct.addUpdatedAct(saved.getId(), saved.getTransshipmentAct());
                        }
                    });
        }

        uploadAct.setImportStatus(status.build());
    }

    private boolean markDuplicate(Set<TransshipmentActData> duplicates,
                                  TransshipmentActData act) {
        val dto = act.getDto();

        boolean duplicateExists = duplicates.stream()
                .map(TransshipmentActData::getDto)
                .anyMatch(d -> d.isDuplicate(dto));

        if (duplicateExists) {
            act.setDuplicate(true);
            return true;
        } else {
            duplicates.add(act);
            return false;
        }
    }

    private void buildProcessingPositions(UploadAct uploadAct,
                                          List<PreprocessedPositionWrapper> preprocessedPositions,
                                          TransshipmentActData transshipmentActData,
                                          Remain remainAmount,
                                          Set<UUID> remainsFailedActs,
                                          String userName,
                                          String userCompanyId) {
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

        Collections.sort(preprocessedPositions);

        List<UUID> shipmentsIdForPermissionCheck = new ArrayList<>();
        List<UUID> producersIdForPermissionCheck = new ArrayList<>();

        MaterialTechnicalResource materialForPermissionCheck =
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
                            transshipmentActData,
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
                    transshipmentActBuilder.merge(uploadAct, transshipmentActData),
                    preprocessedPositions,
                    transshipmentActData,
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

    private void updateExistedAct(TransshipmentAct entity,
                                  UploadAct uploadAct,
                                  List<PreprocessedPositionWrapper> preprocessedPositions,
                                  TransshipmentActData transshipmentActData,
                                  Remain remainAmount,
                                  Set<UUID> remainsFailedActs,
                                  String customsCargoDeclaration,
                                  String userName,
                                  String userCompanyId) {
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
            // Обновляем акт в случае если он еще не утвержден
            // Получение существующих позиций акта
            // Копирование с проставлением нового id используется для предотвращения проблем с идентификацией сущности.
            List<PreprocessedPositionWrapper> existedPositions = entity.getPositions()
                    .stream()
                    .filter(pos -> !pos.isDeleted())
                    .map(processingPositionCopyStrategy::copy)
                    .peek(p -> p.setId(UUID.randomUUID()))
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
                    TransshipmentActPosition position = positionWrapper.getPosition();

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
                    TransshipmentActPosition position = positionWrapper.getPosition();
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
                            position.getAmount().setValue(positionAmount);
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

                            TransshipmentActPosition remain = copyPosition(position);
                            remain.setAmount(new Amount(loadingAmount, position.getAmount().getUom()));

                            updatedPositions.add(new PreprocessedPositionWrapper(remain));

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

                // Если текущие позиции существуют, пытаемся их сопоставить со свободными
                // Если сопоставились - добавляем объем существующей к свободной
                // Если не сопоставились - добавляем существующую как отдельную позицию
                if (!existedPositions.isEmpty()) {
                    existedPositions.forEach(epw -> {
                        TransshipmentActPosition ep = epw.getPosition();

                        TransshipmentActPosition preprocessedPosition = preprocessedPositions.stream()
                                .map(PreprocessedPositionWrapper::getPosition)
                                .filter(p -> epw.isBasedOnSurplus()
                                        || Objects.equals(
                                                p.getCustomsCargoDeclaration(),
                                                extractField(ep.getShipment(), Shipment::getCcd)))
                                .filter(p -> Objects.equals(
                                        extractField(p.getPreviousTransshipmentAct(), TransshipmentAct::getId),
                                        extractField(p.getPreviousTransshipmentAct(), TransshipmentAct::getId)))
                                .filter(p -> Objects.equals(p.getShipment(), ep.getShipment())
                                        || Objects.equals(
                                                p.getInventoryPositionSurplus(),
                                                ep.getInventoryPositionSurplus()))
                                .findFirst()
                                .orElse(null);

                        if (preprocessedPosition != null) {
                            BigDecimal preprocessedPositionValue = preprocessedPosition.getAmount().getValue();
                            preprocessedPosition.getAmount()
                                    .setValue(preprocessedPositionValue.add(ep.getAmount().getValue()));
                        } else {
                            preprocessedPositions.add(new PreprocessedPositionWrapper(ep, epw.isBasedOnSurplus()));
                        }
                    });
                    Collections.sort(preprocessedPositions);
                }

                if (loadingAmount.signum() > 0) {
                    for (PreprocessedPositionWrapper positionWrapper : preprocessedPositions) {
                        TransshipmentActPosition position = positionWrapper.getPosition();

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

                                    TransshipmentActPosition remain = copyPosition(position);
                                    remain.setAmount(new Amount(loadingAmount, position.getAmount().getUom()));

                                    updatedPositions.add(new PreprocessedPositionWrapper(remain));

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

                boolean presentedValidActPositions = isPresentedValidActPositions(preprocessedPositions, entity);
                boolean presentedValidSurplusPositions = isPresentedValidSurplusPositions(preprocessedPositions,
                        loadingAmount, entity);

                // В случае, если масса не подобрана полностью
                // и не существует позиций актов к подбору
                // и не существует позиций излишка, которые можно полностью подобрать - формируем сообщение об ошибке
                if (loadingAmount.signum() > 0
                        && !presentedValidActPositions
                        && !presentedValidSurplusPositions) {

                    status.addValidationError(Fields.customsCargoDeclaration,
                            format(filesImporterMessagesBundle.getString(NOT_ENOUGH_VOLUME_BY_CCD),
                                    customsCargoDeclaration,
                                    extractVehicleNumbers(updatedPositions)));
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

                    for (PreprocessedPositionWrapper positionWrapper : updatedPositions) {
                        TransshipmentActPosition position = positionWrapper.getPosition();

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
            status.addValidationError(Fields.loadingActNumber,
                    format(filesImporterMessagesBundle.getString(NO_NOMINATION_FOR_CARGO_INSPECTION),
                            userName));
            uploadAct.markedInspectorPermissionViolation();
            uploadAct.failed(transshipmentActData.getDto().getId());
            remainAmount.setContinueSelection(false);
        }

        uploadAct.addSaved(saved);
    }

    private void createAct(UploadAct uploadAct,
                           TransshipmentActSaved saved,
                           List<PreprocessedPositionWrapper> preprocessedPositions,
                           TransshipmentActData transshipmentActData,
                           Remain remainAmount,
                           Set<UUID> remainsFailedActs,
                           String customsCargoDeclaration,
                           String userName,
                           String userCompanyId,
                           List<UUID> shipmentsIdForPermissionCheck,
                           List<UUID> producersIdForPermissionCheck,
                           MaterialTechnicalResource materialForPermissionCheck) {
        TransshipmentAct entity = saved.getTransshipmentAct();
        saved.setAction(Action.CREATE);
        Status.Builder<TransshipmentAct> status = saved.getImportStatusBuilder();
        BigDecimal loadingAmount = remainAmount.getValue();
        List<PreprocessedPositionWrapper> updatedPositions = new ArrayList<>();

        for (PreprocessedPositionWrapper positionWrapper : preprocessedPositions) {
            TransshipmentActPosition position = positionWrapper.getPosition();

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

                        TransshipmentActPosition remain = copyPosition(position);
                        remain.setAmount(new Amount(loadingAmount, position.getAmount().getUom()));

                        updatedPositions.add(new PreprocessedPositionWrapper(remain));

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

            status.addValidationError(Fields.customsCargoDeclaration,
                    format(filesImporterMessagesBundle.getString(NOT_ENOUGH_VOLUME_BY_CCD),
                            customsCargoDeclaration,
                            extractVehicleNumbers(updatedPositions)));
            remainsFailedActs.add(entity.getId());
            uploadAct.failed(transshipmentActData.getDto().getId());
            saved.addPosition(TransshipmentActPositionSaved.empty());
            remainAmount.setContinueSelection(false);
            remainAmount.setValue(loadingAmount);
        } else {
            for (PreprocessedPositionWrapper updatedPosition : updatedPositions) {
                TransshipmentActPosition position = updatedPosition.getPosition();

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
            status.addValidationError(Status.Message.Scope.GLOBAL,
                    format(filesImporterMessagesBundle.getString(NO_NOMINATION_FOR_CARGO_INSPECTION),
                            userName));
            uploadAct.markedInspectorPermissionViolation();
            uploadAct.failed(transshipmentActData.getDto().getId());
            remainAmount.setContinueSelection(false);
        }

        uploadAct.addSaved(saved);
    }

    /*
     * Приравниваем излишек инвентаризации к акту приема для корректной сортировки строк.
     */
    private TransshipmentAct buildPreviousActFromSurplus(InventoryPosition inventoryPosition) {
        Inventory inventory = inventoryPosition.getInventory();

        TransshipmentAct act = new TransshipmentAct();
        act.setId(null);
        act.setNumber(String.format("%s (%s)", inventory.getNumber(), inventoryPosition.getNumber()));
        act.setDate(inventory.getDate());
        act.setMaterial(inventoryPosition.getMaterial());

        return act;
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
    private boolean isPositionDateValid(TransshipmentActPosition position, TransshipmentAct transshipmentAct) {
        return !position.getPreviousTransshipmentAct().getDate().isAfter(transshipmentAct.getDate());
    }

    /*
     * Проверка, что среди подбираемых позиций существует позиция на основании акта приема.
     */
    private boolean isPresentedValidActPositions(List<PreprocessedPositionWrapper> preprocessedPositions,
                                                 TransshipmentAct transshipmentAct) {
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
                                                     TransshipmentAct transshipmentAct) {
        return preprocessedPositions.stream()
                .anyMatch(p -> p.isBasedOnSurplus()
                        && p.getPosition().getAmount().getValue().compareTo(loadingAmount) <= 0
                        && isPositionDateValid(p.getPosition(), transshipmentAct));
    }

    private static String extractVehicleNumbers(List<PreprocessedPositionWrapper> updatedPositions) {
        return updatedPositions.stream()
                .map(PreprocessedPositionWrapper::getPosition)
                .map(TransshipmentActPosition::getShipment)
                .filter(Objects::nonNull)
                .map(Shipment::getVehicleNumber)
                .collect(Collectors.joining(", "));
    }

    private BigDecimal getTotal(Collection<TransshipmentActPosition> positions) {
        return positions.stream()
                .map(TransshipmentActPosition::getAmount)
                .map(Amount::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
                            TransshipmentActData transshipmentActData,
                            Uom tonUom,
                            BigDecimal conversionRate) {
        TransshipmentAct entity = saved.getTransshipmentAct();

        BigDecimal amount = getTotal(entity.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .collect(Collectors.toList()));

        entity.setAmount(new Amount(amount, tonUom));

        entity.getPositions().forEach(p -> p.setTransshipmentAct(entity));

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

    private boolean checkActMatchForPermissions(TransshipmentAct entity,
                                                String userCompanyId) {
        return checkActMatchForPermissions(entity,
                userCompanyId,
                Collections.emptyList(),
                Collections.emptyList(),
                null);
    }

    private boolean checkActMatchForPermissions(TransshipmentAct entity,
                                                String userCompanyId,
                                                List<UUID> shipmentsFromPreprocessedPositions,
                                                List<UUID> producersFromPreprocessedPositions,
                                                MaterialTechnicalResource materialFromPreprocessedPositions) {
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
                extractField(entity.getDestinationPoint(), RouteNode::getId),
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
        List<TransshipmentActPosition> positions = wrappedPositions.stream()
                .map(PreprocessedPositionWrapper::getPosition)
                .collect(Collectors.toList());

        fillShipmentsAndProducersForPermissionCheck(shipmentsId, producersId, positions);
    }

    private void fillShipmentsAndProducersForPermissionCheck(List<UUID> shipmentsId,
                                                                List<UUID> producersId,
                                                                List<TransshipmentActPosition> positions) {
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

    private MaterialTechnicalResource getMaterialFromPreprocessedPositions(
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
