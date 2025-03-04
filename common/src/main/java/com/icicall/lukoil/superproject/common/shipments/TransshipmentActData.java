package com.icicall.lukoil.superproject.common.shipments;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
public class TransshipmentActData {
    String type;
    String number;
    LocalDate date;
    String operationPoint;
    String vehicleNumber;
    UUID producerId;
    UUID shipmentConditionId;
    CargoType cargoType;
    UUID departurePointId;
    UUID destinationPointId;
    UUID productId;
}
