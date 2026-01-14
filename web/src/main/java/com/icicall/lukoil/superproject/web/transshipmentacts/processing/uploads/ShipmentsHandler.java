package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class ShipmentsHandler {
    private final Map<ShipmentSearchCriteria, Set<ShipmentDto>> foundShipments = new HashMap<>();
    private final Map<UUID, ProcessingTransshipment> shipmentAllocations = new HashMap<>();

    List<ShipmentDto> findShipments(ShipmentSearchCriteria searchCriteria,
                                    Function<ShipmentSearchCriteria, List<ShipmentDto>> defaultProducer) {
        Collection<ShipmentDto> shipments =
                foundShipments.computeIfAbsent(searchCriteria, k -> new HashSet<>(defaultProducer.apply(k)));
        return new ArrayList<>(shipments);
    }

    BigDecimal getFreeShipmentAmount(@NonNull ShipmentDto shipment, @NonNull Operation operation) {
        return findProcessingTransshipment(shipment, operation)
                .getFreeVolume(operation);
    }

    void setupAvailableShipmentAmount(@NonNull ShipmentDto shipment, @NonNull Operation operation, BigDecimal amount) {
        findProcessingTransshipment(shipment, operation)
                .setAmount(amount);
    }

    void writeOffShipmentAmount(@NonNull ShipmentDto shipment,
                                @NonNull Operation operation,
                                TransshipmentActDto act,
                                TransshipmentActPositionDto position,
                                BigDecimal amount) {
        ProcessingTransshipment processingTransshipment = findProcessingTransshipment(shipment, operation);
        processingTransshipment.writeOffShipmentAmount(act, position, amount);
    }

    private ProcessingTransshipment findProcessingTransshipment(ShipmentDto shipment, Operation operation) {
        return shipmentAllocations.computeIfAbsent(shipment.getId(),
                k -> new ProcessingTransshipment(shipment, operation));
    }

    boolean isProcessed(@NonNull ShipmentDto shipment, @NonNull Operation operation, @NonNull UUID excludeActId) {
        ProcessingTransshipment processingTransshipment = shipmentAllocations.get(shipment.getId());

        return processingTransshipment != null && processingTransshipment.containAnyActs(operation, excludeActId);
    }

    private static class ProcessingTransshipment {
        final ShipmentDto shipment;
        BigDecimal amount;
        final Collection<ProcessingTransshipmentAct> acts = new ArrayList<>();

        ProcessingTransshipment(ShipmentDto shipment, Operation operation) {
            this.shipment = shipment;

            if (operation == Operation.RECEIPT) {
                amount = shipment.getWeight();
            } else {
                amount = null;
            }
        }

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
