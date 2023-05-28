package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.NonNull;

import java.util.UUID;

public interface TransportationOrders {
    TransportationOrder add(TransportationOrder transportationOrder);

    int getNextSerialNumber(@NonNull UUID transportationContractId);
}
