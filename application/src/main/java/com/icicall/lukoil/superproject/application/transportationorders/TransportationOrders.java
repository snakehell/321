package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface TransportationOrders {

    Optional<TransportationOrder> find(TransportationOrderSearchCriteria searchCriteria);

    TransportationOrder add(TransportationOrder transportationOrder);

    int getNextSerialNumber(@NonNull UUID transportationContractId);

    Optional<TransportationOrder> findLastLinkedTransportationOrder(@NonNull Integer planBatchId);
}
