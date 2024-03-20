package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TransshipmentActsData {
    final String number;
    final LocalDate date;
    final RouteNode transshipmentPoint;
    final RouteNode destinationPoint;
    final MaterialTechnicalResource material;
    final String vehicleNumber;
    @Getter
    final Collection<TransshipmentActData> transshipmentActData;
    final Map<UUID, UUID> transshipmentActDataMapping;
    final TransshipmentActsDataHolder savingTransshipmentActs;
    //TODO: refactor
    final Collection<TransshipmentAct> foundTransshipmentActs;
    final Collection<TransshipmentActsData> previousActsData;
    @Getter
    List<TransshipmentActSaved> saved = new ArrayList<>();
    @Getter
    @Setter
    Status<TransshipmentAct> importStatus;

    public TransshipmentActsData(ActGroupKey actGroup,
                                 Collection<TransshipmentActData> transshipmentActData,
                                 TransshipmentActsDataHolder savingTransshipmentActs) {
        this(actGroup, transshipmentActData, savingTransshipmentActs, Collections.emptyList());
    }

    public TransshipmentActsData(ActGroupKey actGroup,
                                 Collection<TransshipmentActData> transshipmentActData,
                                 TransshipmentActsDataHolder savingTransshipmentActs,
                                 Collection<TransshipmentActsData> previousActsData) {
        number = actGroup.getNumber();
        date = actGroup.getDate();
        transshipmentPoint = actGroup.getTransshipmentPoint();
        destinationPoint = actGroup.getDestinationPoint();
        material = actGroup.getMaterial();
        vehicleNumber = actGroup.getVehicleNumber();

        this.transshipmentActData = transshipmentActData;
        this.savingTransshipmentActs = savingTransshipmentActs;
        this.foundTransshipmentActs = new HashSet<>();
        this.previousActsData = previousActsData;
        transshipmentActDataMapping = new HashMap<>();
    }

    public TransshipmentAct create() {
        return savingTransshipmentActs.createEntity();
    }

    public boolean isPreviousActsDataExists(UUID id) {
        return !CollectionUtils.isEmpty(previousActsData)
                && previousActsData.stream()
                    .anyMatch(prev -> prev.containDto(id));
    }

    public Optional<TransshipmentAct> findPreviousAct(UUID id) {
        if (CollectionUtils.isEmpty(previousActsData)) {
            return Optional.empty();
        }
        return previousActsData.stream()
                .filter(prev -> prev.containDto(id))
                .findFirst()
                .map(data -> data.getTransshipmentAct(id));
    }

    public void failed(UUID id) {
        transshipmentActDataMapping.put(id, null);
    }

    public void addUpdatedAct(UUID id, TransshipmentAct transshipmentAct) {
        transshipmentActDataMapping.put(id, transshipmentAct.getId());
        savingTransshipmentActs.addAct(transshipmentAct);
    }

    public void addFoundAct(UUID id, TransshipmentAct transshipmentAct) {
        transshipmentActDataMapping.put(id, transshipmentAct.getId());
        foundTransshipmentActs.add(transshipmentAct);
    }

    public TransshipmentActSaved addSaved(TransshipmentActSaved saved) {
        return this.saved.stream()
                .filter(p -> Objects.equals(p.getId(), saved.getId()))
                .findFirst()
                .orElseGet(() -> {
                    this.saved.add(saved);
                    return saved;
                });
    }

    public boolean isPositionImportFailed() {
        return saved.stream()
                .anyMatch(TransshipmentActSaved::isImportFailed);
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

    @Getter
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    public static class TransshipmentActSaved {
        @Setter
        Action action;
        @EqualsAndHashCode.Include
        UUID id;
        String number;
        LocalDate date;
        List<TransshipmentActPositionSaved> positions = new ArrayList<>();
        @Setter
        Status.Builder<TransshipmentAct> importStatusBuilder = Status.builder();

        public TransshipmentActSaved(TransshipmentAct act) {
            id = act.getId();
            number = act.getNumber();
            date = act.getDate();
        }

        public boolean isImportFailed() {
            return importStatusBuilder.hasErrors();
        }

        public Status<TransshipmentAct> getImportStatus() {
            return importStatusBuilder.build();
        }

        public void addPosition(TransshipmentActPositionSaved positionSaved) {
            if (!positions.contains(positionSaved)) {
                positions.add(positionSaved);
            }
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

        public TransshipmentActPositionSaved(TransshipmentActPosition position,
                                             String customsCargoDeclaration,
                                             TransshipmentAct previousTransshipmentAct) {
            id = position.getId();
            shipment = position.getShipment();
            containerNumber = position.getContainerNumber();
            planBatch = position.getPlanBatch();
            tankerloadPosition = position.getTankerloadPosition();
            inventoryPositionSurplus = position.getInventoryPositionSurplus();
            value = position.getAmount().getValue();
            this.customsCargoDeclaration = customsCargoDeclaration;

            if (previousTransshipmentAct != null) {
                previousActNumber = previousTransshipmentAct.getNumber();
                previousActDate = previousTransshipmentAct.getDate();
            } else {
                previousActNumber = null;
                previousActDate = null;
            }
        }

        public static TransshipmentActPositionSaved empty() {
            return new TransshipmentActPositionSaved(null,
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
