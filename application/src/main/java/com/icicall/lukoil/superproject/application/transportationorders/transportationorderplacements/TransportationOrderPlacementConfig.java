package com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;

import java.util.ResourceBundle;

public interface TransportationOrderPlacementConfig {
    LocalUserPresentation getUserPresentation();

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
