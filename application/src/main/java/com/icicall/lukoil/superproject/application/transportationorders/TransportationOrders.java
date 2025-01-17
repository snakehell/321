package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface TransportationOrders {

    Optional<TransportationOrder> find(TransportationOrderSearchCriteria searchCriteria);

    TransportationOrder add(TransportationOrder transportationOrder);

    Collection<TransportationOrder> getAll(@NonNull TransportationOrderSearchCriteria searchCriteria);

    int getNextSerialNumber(@NonNull UUID transportationContractId);

    int getNextOutgoingNumber(@NonNull UUID transportationContractId);

    Optional<TransportationOrder> findLastLinkedTransportationOrder(@NonNull Integer planBatchId);

    Optional<Integer> findMaxChangeNumberFromRelatedOrder(@NonNull Integer outgoingNumber,
                                                          @NonNull UUID transportationContractId);
}
