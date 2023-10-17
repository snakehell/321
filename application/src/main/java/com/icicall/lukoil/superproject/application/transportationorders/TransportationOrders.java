package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.NonNull;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface TransportationOrders {

    Optional<TransportationOrder> find(TransportationOrderSearchCriteria searchCriteria);

    TransportationOrder get(UUID id);

    TransportationOrder add(TransportationOrder transportationOrder);

    Collection<TransportationOrder> getAll(@NonNull TransportationOrderSearchCriteria searchCriteria);

    int getNextSerialNumber(@NonNull UUID transportationContractId);

    int getNextOutgoingNumber(CargoType cargoType);

    Optional<TransportationOrder> findLastLinkedTransportationOrder(@NonNull Integer planBatchId);

    Optional<TransportationOrder> findTransportationOrderBy(@NonNull String servicePaymentId);

    Optional<Integer>  getMaxChangeNumberFromRelatedOrder(@NonNull Integer outgoingNumber,
                                                          @NonNull LocalDate outgoingNumberDate);
}
