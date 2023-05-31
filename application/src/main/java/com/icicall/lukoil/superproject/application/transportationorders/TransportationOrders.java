package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;

import java.util.Optional;

public interface TransportationOrders {

    Optional<TransportationOrder> find(TransportationOrderSearchCriteria searchCriteria);

    TransportationOrder add(TransportationOrder transportationOrder);
}
