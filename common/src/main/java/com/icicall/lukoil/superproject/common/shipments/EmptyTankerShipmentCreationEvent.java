package com.icicall.lukoil.superproject.common.shipments;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
public class EmptyTankerShipmentCreationEvent {
    String notifyType;
    UUID id;
    LocalDate date;
    String number;
    String producerName;
    String productName;
    String destinationPointName;
    String contract;
    String ccd;
    String vehicleNumber;
    CargoType cargoType;
    UUID departurePointId;
    UUID destinationPointId;
    UUID productId;
    UUID producerId;
    UUID shipmentConditionId;
}
