package com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements;

import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;

import java.util.ResourceBundle;

public interface TransportationOrderPlacementConfig {
    ResponsiblePersonDto getUserPresentation();

    TransportationOrderType getOrderType();

    TransportationOrderOperationType getOperationType();

    ResourceBundle getTransportationOrderPlacementBundle();

    default boolean isCreation() {
        return getOperationType() == TransportationOrderOperationType.CREATION;
    }

    default boolean isMultipleCorrection() {
        return getOrderType() == TransportationOrderType.MULTIPLE
                && getOperationType() == TransportationOrderOperationType.CORRECTION;
    }
}
