package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.Action;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.Value;
import org.springframework.util.CollectionUtils;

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
import java.util.UUID;
import java.util.stream.Collectors;

public class UploadAct {
    @Getter(value = AccessLevel.PACKAGE)
    final Operation operation;
    @Getter(value = AccessLevel.PACKAGE)
    final String number;
    @Getter(value = AccessLevel.PACKAGE)
    final LocalDate date;
    @Getter(value = AccessLevel.PACKAGE)
    final Collection<ConvertedData> source;
    @Getter(value = AccessLevel.PACKAGE)
    List<TransshipmentActSaved> saved = new ArrayList<>();

    final String vehicleNumber;
    boolean enabledFifo;
    final Map<UUID, UUID> transshipmentActDataMapping;
    //TODO: refactor
    final Collection<TransshipmentActDto> foundTransshipmentActs;

    final Collection<UploadAct> previousActsData;

    final TransshipmentActsDataHolder savingTransshipmentActs;

    UploadAct(UploadActGroupKey actGroup,
              Collection<ConvertedData> convertedData,
              TransshipmentActsDataHolder savingTransshipmentActs) {
        this(actGroup, convertedData, savingTransshipmentActs, Collections.emptyList());
    }

    UploadAct(UploadActGroupKey actGroup,
              Collection<ConvertedData> convertedData,
              TransshipmentActsDataHolder savingTransshipmentActs,
              Collection<UploadAct> previousActsData) {
        operation = actGroup.getOperation();
        number = actGroup.getNumber();
        date = actGroup.getDate();
        vehicleNumber = actGroup.getVehicleNumber();
        enabledFifo = actGroup.isEnabledFifo();

        this.source = convertedData;
        this.savingTransshipmentActs = savingTransshipmentActs;
        this.foundTransshipmentActs = new HashSet<>();
        this.previousActsData = previousActsData;
        transshipmentActDataMapping = new HashMap<>();
    }

    TransshipmentActDto create() {
        return TransshipmentActDto.builder()
                .operation(operation)
                .cargoType(CargoType.OIL_PRODUCT)
                .build();
    }

    boolean isPreviousActsDataExists(UUID id) {
        return !CollectionUtils.isEmpty(previousActsData)
                && previousActsData.stream()
                    .anyMatch(prev -> prev.containDto(id));
    }

    Optional<TransshipmentActDto> findPreviousAct(UUID id) {
        if (CollectionUtils.isEmpty(previousActsData)) {
            return Optional.empty();
        }
        return previousActsData.stream()
                .filter(prev -> prev.containDto(id))
                .findFirst()
                .map(data -> data.getTransshipmentAct(id));
    }

    void failed(UUID id) {
        transshipmentActDataMapping.put(id, null);
    }

    void addUpdatedAct(UUID id, TransshipmentActDto transshipmentAct) {
        addMapping(id, transshipmentAct);
        savingTransshipmentActs.addAct(transshipmentAct);
    }

    void addFoundAct(UUID id, TransshipmentActDto transshipmentAct) {
        addMapping(id, transshipmentAct);
        foundTransshipmentActs.add(transshipmentAct);
    }

    void addMapping(UUID id, TransshipmentActDto transshipmentAct) {
        UUID actId = transshipmentAct == null
                ? null
                : transshipmentAct.getId();
        transshipmentActDataMapping.put(id, actId);
    }

    void markedInspectorPermissionViolation() {
        savingTransshipmentActs.setActsMatchInspectorPermissions(false);
    }

    TransshipmentActSaved addSaved(TransshipmentActSaved saved) {
        return this.saved.stream()
                .filter(p -> Objects.equals(p.getId(), saved.getId()))
                .findFirst()
                .orElseGet(() -> {
                    this.saved.add(saved);
                    return saved;
                });
    }

    Integer getPriority() {
        return source.stream()
                .map(ConvertedData::getDto)
                .map(TransshipmentActUploadDto::getLineNumber)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

    TransshipmentActDto getTransshipmentAct(UUID id) {
        UUID actId = transshipmentActDataMapping.get(id);
        if (actId != null) {
            return savingTransshipmentActs.findAct(actId)
                    .or(() -> foundTransshipmentActs.stream()
                            .filter(a -> actId.equals(a.getId()))
                            .findFirst())
                    .orElse(null);
        }
        return null;
    }

    private boolean containDto(UUID id) {
        if (CollectionUtils.isEmpty(source)) {
            return false;
        }
        return transshipmentActDataMapping.containsKey(id);
    }

    Collection<UUID> getDtoIdsForAct(TransshipmentActDto act) {
        return transshipmentActDataMapping.entrySet()
                .stream()
                .filter(e -> Objects.equals(e.getValue(), act.getId()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    void allFailed() {
        transshipmentActDataMapping.entrySet()
                .forEach(e -> e.setValue(null));
    }

    BigDecimal getFreeVolume(ShipmentDto shipment) {
        return savingTransshipmentActs.getFreeShipmentAmount(shipment, operation);
    }

    void setupAvailableShipmentAmount(@NonNull ShipmentDto shipment, BigDecimal amount) {
        savingTransshipmentActs.setupAvailableShipmentAmount(shipment, amount);
    }

    void writeOffShipmentAmount(ShipmentDto shipment,
                                TransshipmentActDto act,
                                TransshipmentActPositionDto position,
                                BigDecimal amount) {
        savingTransshipmentActs.writeOffShipmentAmount(shipment, act, position, amount);
    }

    boolean isProcessedShipment(@NonNull ShipmentDto shipment, @NonNull UUID excludeActId) {
        return savingTransshipmentActs.isProcessed(shipment, operation, excludeActId);
    }

    @Getter
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class TransshipmentActSaved {
        @Setter
        Action action;
        @EqualsAndHashCode.Include
        UUID id;
        TransshipmentActDto transshipmentAct;
        List<TransshipmentActPositionSaved> positions = new ArrayList<>();
        UploadResult.Builder<TransshipmentActDto> importStatusBuilder = UploadResult.builder();

        TransshipmentActSaved(TransshipmentActDto act) {
            id = act.getId();
            transshipmentAct = act;
        }

        UploadResult<TransshipmentActDto> getImportStatus() {
            if (importStatusBuilder.hasErrors()) {
                importStatusBuilder.withStatus(UploadStatus.PROCESSING_ERROR);
            } else {
                importStatusBuilder.withStatus(UploadStatus.PROCESSED);
            }
            importStatusBuilder.withObject(transshipmentAct);

            return importStatusBuilder.build();
        }

        void addPosition(TransshipmentActPositionSaved positionSaved) {
            if (!positions.contains(positionSaved)) {
                positions.add(positionSaved);
            }
        }

        public String getNumber() {
            return transshipmentAct != null
                    ? transshipmentAct.getNumber()
                    : null;
        }

        public LocalDate getDate() {
            return transshipmentAct != null
                    ? transshipmentAct.getDate()
                    : null;
        }

        public boolean isImportFailed() {
            return importStatusBuilder.hasErrors();
        }

        boolean isContainPosition(UUID positionId) {
            return positions.stream()
                    .anyMatch(p -> Objects.equals(p.getId(), positionId));
        }
    }

    @Value
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class TransshipmentActPositionSaved {
        @EqualsAndHashCode.Include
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
        TransshipmentActPositionDto transshipmentActPosition;

        TransshipmentActPositionSaved(TransshipmentActPositionDto position,
                                      String customsCargoDeclaration,
                                      TransshipmentActDto previousTransshipmentAct) {
            this(position, customsCargoDeclaration, null, previousTransshipmentAct, position.getAmount().getValue());
        }

        TransshipmentActPositionSaved(TransshipmentActPositionDto position,
                                      String customsCargoDeclaration,
                                      String containerNumber,
                                      TransshipmentActDto previousTransshipmentAct,
                                      BigDecimal value) {
            id = position.getId();
            shipment = position.getShipment();
            planBatch = position.getPlanBatch();
            tankerloadPosition = position.getTankerloadPosition();
            inventoryPositionSurplus = position.getInventoryPositionSurplus();
            this.value = value;
            this.customsCargoDeclaration = customsCargoDeclaration;
            this.containerNumber = containerNumber;

            if (previousTransshipmentAct != null) {
                previousActNumber = previousTransshipmentAct.getNumber();
                previousActDate = previousTransshipmentAct.getDate();
            } else {
                previousActNumber = null;
                previousActDate = null;
            }
            transshipmentActPosition = position;
        }

        static TransshipmentActPositionSaved empty() {
            return new TransshipmentActPositionSaved(null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null);
        }
    }
}
