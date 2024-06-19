package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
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
    final Collection<TransshipmentActData> transshipmentActData;
    @Getter(value = AccessLevel.PACKAGE)
    List<TransshipmentActSaved> saved = new ArrayList<>();
    @Getter(value = AccessLevel.PACKAGE)
    @Setter(value = AccessLevel.PACKAGE)
    Status<TransshipmentAct> importStatus;

    final String vehicleNumber;
    boolean enabledFifo;
    final Map<UUID, UUID> transshipmentActDataMapping;
    //TODO: refactor
    final Collection<TransshipmentAct> foundTransshipmentActs;

    final Collection<UploadAct> previousActsData;

    final TransshipmentActsDataHolder savingTransshipmentActs;

    UploadAct(UploadActGroupKey actGroup,
              Collection<TransshipmentActData> transshipmentActData,
              TransshipmentActsDataHolder savingTransshipmentActs) {
        this(actGroup, transshipmentActData, savingTransshipmentActs, Collections.emptyList());
    }

    UploadAct(UploadActGroupKey actGroup,
              Collection<TransshipmentActData> transshipmentActData,
              TransshipmentActsDataHolder savingTransshipmentActs,
              Collection<UploadAct> previousActsData) {
        operation = actGroup.getOperation();
        number = actGroup.getNumber();
        date = actGroup.getDate();
        vehicleNumber = actGroup.getVehicleNumber();
        enabledFifo = actGroup.isEnabledFifo();

        this.transshipmentActData = transshipmentActData;
        this.savingTransshipmentActs = savingTransshipmentActs;
        this.foundTransshipmentActs = new HashSet<>();
        this.previousActsData = previousActsData;
        transshipmentActDataMapping = new HashMap<>();
    }

    TransshipmentAct create() {
        TransshipmentAct act = new TransshipmentAct();

        act.setOperation(operation);
        act.setCargoType(CargoType.OIL_PRODUCT);

        return act;
    }

    boolean isPreviousActsDataExists(UUID id) {
        return !CollectionUtils.isEmpty(previousActsData)
                && previousActsData.stream()
                    .anyMatch(prev -> prev.containDto(id));
    }

    Optional<TransshipmentAct> findPreviousAct(UUID id) {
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

    void addUpdatedAct(UUID id, TransshipmentAct transshipmentAct) {
        transshipmentActDataMapping.put(id, transshipmentAct.getId());
        savingTransshipmentActs.addAct(transshipmentAct);
    }

    void addFoundAct(UUID id, TransshipmentAct transshipmentAct) {
        transshipmentActDataMapping.put(id, transshipmentAct.getId());
        foundTransshipmentActs.add(transshipmentAct);
    }

    void markedInspectorPermissionViolation() {
        savingTransshipmentActs.markedInspectorPermissionViolation();
    }

    boolean isActMatchInspectorPermissions() {
        return savingTransshipmentActs.isActMatchInspectorPermissions();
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
        return transshipmentActData.stream()
                .map(TransshipmentActData::getDto)
                .map(TransshipmentActUploadDto::getLineNumber)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

    private TransshipmentAct getTransshipmentAct(UUID id) {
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
        if (CollectionUtils.isEmpty(transshipmentActData)) {
            return false;
        }
        return transshipmentActDataMapping.containsKey(id);
    }

    Collection<UUID> getDtoIdsForAct(TransshipmentAct act) {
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

    BigDecimal getFreeVolume(Shipment shipment) {
        return savingTransshipmentActs.getFreeShipmentAmount(shipment, operation);
    }

    void setupAvailableShipmentAmount(@NonNull Shipment shipment, BigDecimal amount) {
        savingTransshipmentActs.setupAvailableShipmentAmount(shipment, amount);
    }

    void writeOffShipmentAmount(Shipment shipment,
                                TransshipmentAct act,
                                TransshipmentActPosition position,
                                BigDecimal amount) {
        savingTransshipmentActs.writeOffShipmentAmount(shipment, act, position, amount);
    }

    boolean isProcessedShipment(@NonNull Shipment shipment, @NonNull UUID excludeActId) {
        return savingTransshipmentActs.isProcessed(shipment, operation, excludeActId);
    }

    @Getter
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class TransshipmentActSaved {
        @Setter
        Action action;
        @EqualsAndHashCode.Include
        UUID id;
        TransshipmentAct transshipmentAct;
        List<TransshipmentActPositionSaved> positions = new ArrayList<>();
        @Setter
        Status.Builder<TransshipmentAct> importStatusBuilder = Status.builder();

        TransshipmentActSaved(TransshipmentAct act) {
            id = act.getId();
            transshipmentAct = act;
        }

        Status<TransshipmentAct> getImportStatus() {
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
    }

    @Value
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class TransshipmentActPositionSaved {
        @EqualsAndHashCode.Include
        UUID id;
        Shipment shipment;
        String containerNumber;
        PlanBatch planBatch;
        TankerloadPosition tankerloadPosition;
        InventoryPosition inventoryPositionSurplus;
        BigDecimal value;
        String customsCargoDeclaration;
        String previousActNumber;
        LocalDate previousActDate;
        TransshipmentActPosition transshipmentActPosition;

        TransshipmentActPositionSaved(TransshipmentActPosition position,
                                      String customsCargoDeclaration,
                                      TransshipmentAct previousTransshipmentAct) {
            this(position, customsCargoDeclaration, null, previousTransshipmentAct, position.getAmount().getValue());
        }

        TransshipmentActPositionSaved(TransshipmentActPosition position,
                                      String customsCargoDeclaration,
                                      String containerNumber,
                                      TransshipmentAct previousTransshipmentAct,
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
