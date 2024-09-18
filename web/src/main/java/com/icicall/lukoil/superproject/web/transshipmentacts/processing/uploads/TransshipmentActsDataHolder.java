package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActsDataHolder {
    final Set<TransshipmentActDto> acts = new HashSet<>();
    final Map<UUID, ProcessingTransshipment> shipmentAllocations = new HashMap<>();

    @Getter
    @Setter
    boolean actsMatchInspectorPermissions = true;

    public void addAct(TransshipmentActDto transshipmentAct) {
        if (transshipmentAct != null) {
            acts.removeIf(a -> Objects.equals(a.getId(), transshipmentAct.getId()));
            acts.add(transshipmentAct);
        }
    }

    public void cleanActs() {
        acts.clear();
    }

    Collection<TransshipmentActDto> getActs() {
        return new ArrayList<>(acts);
    }

    Optional<TransshipmentActDto> findAct(@NonNull UUID actId) {
        if (CollectionUtils.isEmpty(acts)) {
            return Optional.empty();
        }
        return acts.stream()
                .filter(a -> Objects.equals(a.getId(), actId))
                .findFirst();
    }

    boolean isEmpty() {
        return acts.isEmpty();
    }

    BigDecimal getFreeShipmentAmount(@NonNull ShipmentDto shipment, @NonNull Operation operation) {
        return findProcessingTransshipment(shipment)
                .getFreeVolume(operation);
    }

    void setupAvailableShipmentAmount(@NonNull ShipmentDto shipment, BigDecimal amount) {
        findProcessingTransshipment(shipment)
                .setAmount(amount);
    }

    void writeOffShipmentAmount(ShipmentDto shipment,
                                TransshipmentActDto act,
                                TransshipmentActPositionDto position,
                                BigDecimal amount) {
        ProcessingTransshipment processingTransshipment = findProcessingTransshipment(shipment);
        processingTransshipment.writeOffShipmentAmount(act, position, amount);
    }

    private ProcessingTransshipment findProcessingTransshipment(ShipmentDto shipment) {
        return shipmentAllocations.computeIfAbsent(shipment.getId(), k -> new ProcessingTransshipment(shipment));
    }

    boolean isProcessed(@NonNull ShipmentDto shipment, @NonNull Operation operation, @NonNull UUID excludeActId) {
        ProcessingTransshipment processingTransshipment = shipmentAllocations.get(shipment.getId());

        return processingTransshipment != null && processingTransshipment.containAnyActs(operation, excludeActId);
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private static class ProcessingTransshipment {
        final ShipmentDto shipment;
        BigDecimal amount;
        final Collection<ProcessingTransshipmentAct> acts = new ArrayList<>();

        BigDecimal getFreeVolume(Operation operation) {
            BigDecimal availableAmount = operation == Operation.RECEIPT
                    ? ObjectUtils.extractField(shipment, ShipmentDto::getWeight, BigDecimal.ZERO)
                    : amount;

            if (availableAmount == null) {
                return null;
            }

            return acts.stream()
                    .filter(i -> i.getOperation() == operation)
                    .map(ProcessingTransshipmentAct::getAmount)
                    .reduce(availableAmount, BigDecimal::subtract);
        }

        void writeOffShipmentAmount(TransshipmentActDto act,
                                    TransshipmentActPositionDto position,
                                    BigDecimal amount) {
            ProcessingTransshipmentAct found = acts.stream()
                    .filter(a -> Objects.equals(a.getActId(), act.getId()) && Objects.equals(a.getPositionId(),
                            position.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        ProcessingTransshipmentAct processingTransshipmentAct =
                                new ProcessingTransshipmentAct(act, position);
                        acts.add(processingTransshipmentAct);
                        return processingTransshipmentAct;
                    });
            found.setAmount(amount);
        }

        boolean containAnyActs(@NonNull Operation operation, @NonNull UUID excludeActId) {
            return acts.stream()
                    .anyMatch(a -> a.getOperation() == operation && !Objects.equals(a.getActId(), excludeActId));
        }

        void setAmount(BigDecimal amount) {
            if (this.amount == null) {
                this.amount = amount;
            }
        }
    }

    @Getter(AccessLevel.PRIVATE)
    private static class ProcessingTransshipmentAct {
        UUID actId;
        Operation operation;
        UUID positionId;
        @Setter
        BigDecimal amount;

        ProcessingTransshipmentAct(TransshipmentActDto act, TransshipmentActPositionDto position) {
            this.actId = act.getId();
            this.operation = act.getOperation();
            this.positionId = position.getId();
        }
    }
}
