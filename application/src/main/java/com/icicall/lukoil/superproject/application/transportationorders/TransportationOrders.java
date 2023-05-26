package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;

public interface TransportationOrders {
    TransportationOrder add(TransportationOrder transportationOrder);

    int getNextSerialNumber();
}
