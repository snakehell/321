package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import lombok.AllArgsConstructor;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
@AllArgsConstructor
class UniqueShipmentData {
    String containerNumber;
    LocalDate shipmentDate;
    String waybillNumber;
    String vehicleNumber;
    UUID materialTechnicalResourceId;

    UniqueShipmentData(ShipmentDto shipment, String containerNumber) {
        this.containerNumber = containerNumber;

        if (shipment != null) {
            this.shipmentDate = shipment.getShipmentDate();
            this.waybillNumber = shipment.getWaybillNumber();
            this.vehicleNumber = shipment.getVehicleNumber();
            this.materialTechnicalResourceId = shipment.getMaterialTechnicalResource().getId();
        } else {
            this.shipmentDate = null;
            this.waybillNumber = null;
            this.vehicleNumber = null;
            this.materialTechnicalResourceId = null;
        }
    }
}
