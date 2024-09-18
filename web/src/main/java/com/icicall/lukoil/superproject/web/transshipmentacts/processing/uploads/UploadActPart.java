package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.NonNull;
import lombok.Value;

import java.util.HashMap;
import java.util.Map;

@Value
class UploadActPart {
    RouteNodeDto transshipmentPoint;
    RouteNodeDto destinationPoint;
    MaterialTechnicalResourceNodeDto material;

    Map<UniqueShipmentData, TransshipmentActDto> lastSavedActByShipment = new HashMap<>();

    static UploadActPart build(ConvertedData convertedData, Operation operation) {
        return new UploadActPart(convertedData.getActTransshipmentPoint(operation).getValue(),
                convertedData.getActDestinationPoint(operation),
                convertedData.getActMaterial(operation).getValue());
    }

    void addActMapping(@NonNull UniqueShipmentData shipmentData, TransshipmentActDto transshipmentAct) {
        lastSavedActByShipment.put(shipmentData, transshipmentAct);
    }

    TransshipmentActDto getLastActMapping(@NonNull UniqueShipmentData shipmentData) {
        return lastSavedActByShipment.get(shipmentData);
    }
}
