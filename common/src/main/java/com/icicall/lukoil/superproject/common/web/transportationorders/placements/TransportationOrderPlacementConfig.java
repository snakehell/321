package com.icicall.lukoil.superproject.common.web.transportationorders.placements;

import com.icicall.lukoil.superproject.common.web.counterparties.ConsigneeNaming;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;

import java.util.List;
import java.util.ResourceBundle;
import java.util.function.BiFunction;

public interface TransportationOrderPlacementConfig {
    ResponsiblePersonDto getUserPresentation();

    TransportationOrderType getOrderType();

    TransportationOrderOperationType getOperationType();

    boolean isDraft();

    boolean isPreview();

    ResourceBundle getTransportationOrderPlacementBundle();

    BiFunction<ResourceBundle, Enum<?>, String> getEnumDescriptionFromBundle();

    ConsigneeNaming getConsigneeNamingHelper();

    BiFunction<String, List<String>, String> getGenerateFileNameFunction();

    default boolean isCreation() {
        return getOperationType() == TransportationOrderOperationType.CREATION;
    }

    default boolean isCorrection() {
        return getOperationType() == TransportationOrderOperationType.CORRECTION;
    }

    default boolean isOverwrite() {
        return getOperationType() == TransportationOrderOperationType.OVERWRITE;
    }
}
