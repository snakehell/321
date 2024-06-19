package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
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
    final Set<TransshipmentAct> acts = new HashSet<>();
    final Map<UUID, ProcessingTransshipment> shipmentAllocations = new HashMap<>();
    boolean actsMatchInspectorPermissions = true;

    public void addAct(TransshipmentAct transshipmentAct) {
        if (transshipmentAct != null) {
            acts.removeIf(a -> Objects.equals(a.getId(), transshipmentAct.getId()));
            acts.add(transshipmentAct);
        }
    }

    public void cleanActs() {
        acts.clear();
    }

    Collection<TransshipmentAct> getActs() {
        return new ArrayList<>(acts);
    }

    Optional<TransshipmentAct> findAct(@NonNull UUID actId) {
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

    BigDecimal getFreeShipmentAmount(@NonNull Shipment shipment, @NonNull Operation operation) {
        return findProcessingTransshipment(shipment)
                .getFreeVolume(operation);
    }

    void setupAvailableShipmentAmount(@NonNull Shipment shipment, BigDecimal amount) {
        findProcessingTransshipment(shipment)
                .setAmount(amount);
    }

    void writeOffShipmentAmount(Shipment shipment,
                                TransshipmentAct act,
                                TransshipmentActPosition position,
                                BigDecimal amount) {
        ProcessingTransshipment processingTransshipment = findProcessingTransshipment(shipment);
        processingTransshipment.writeOffShipmentAmount(act, position, amount);
    }

    private ProcessingTransshipment findProcessingTransshipment(Shipment shipment) {
        return shipmentAllocations.computeIfAbsent(shipment.getId(), k -> new ProcessingTransshipment(shipment));
    }

    boolean isProcessed(@NonNull Shipment shipment, @NonNull Operation operation, @NonNull UUID excludeActId) {
        ProcessingTransshipment processingTransshipment = shipmentAllocations.get(shipment.getId());

        return processingTransshipment != null && processingTransshipment.containAnyActs(operation, excludeActId);
    }

    void markedInspectorPermissionViolation() {
        actsMatchInspectorPermissions = false;
    }

    boolean isActMatchInspectorPermissions() {
        return actsMatchInspectorPermissions;
    }

    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private static class ProcessingTransshipment {
        final Shipment shipment;
        BigDecimal amount;
        final Collection<ProcessingTransshipmentAct> acts = new ArrayList<>();

        BigDecimal getFreeVolume(Operation operation) {
            BigDecimal availableAmount = operation == Operation.RECEIPT
                    ? ObjectUtils.extractField(shipment, Shipment::getWeight, BigDecimal.ZERO)
                    : amount;

            if (availableAmount == null) {
                return null;
            }

            return acts.stream()
                    .filter(i -> i.getOperation() == operation)
                    .map(ProcessingTransshipmentAct::getAmount)
                    .reduce(availableAmount, BigDecimal::subtract);
        }

        void writeOffShipmentAmount(TransshipmentAct act,
                                    TransshipmentActPosition position,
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

        ProcessingTransshipmentAct(TransshipmentAct act, TransshipmentActPosition position) {
            this.actId = act.getId();
            this.operation = act.getOperation();
            this.positionId = position.getId();
        }
    }
}
