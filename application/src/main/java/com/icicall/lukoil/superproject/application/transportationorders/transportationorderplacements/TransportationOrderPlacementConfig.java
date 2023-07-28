package com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;

import java.util.ResourceBundle;

public interface TransportationOrderPlacementConfig {
    LocalUserPresentation getUserPresentation();

    TransportationOrderType getOrderType();

    ResourceBundle getTransportationOrderPlacementBundle();
}
