package com.icicall.lukoil.superproject.integration.transshipmentacts.in;

import java.util.Collection;

public interface AcceptanceData<T extends AcceptanceData.PositionData> {
    String getCargoMovementTypeKey();

    Collection<T> getAcceptances();

    interface PositionData {
        String getAcceptanceTransportNumber();
    }
}
