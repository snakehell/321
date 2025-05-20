package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class TransshipmentActPositionSearchCriteria {
    LocalDate sinceDate;
    LocalDate tillDate;
    CargoType cargoType;
    UUID shipmentConditionId;
    List<String> documentNumbers;
    List<UUID> actTypeIds;
    UUID producerId;
    String producerName;
    UUID operationPointId;
    String operationPointName;
    LocalDate shipmentDateSince;
    LocalDate shipmentDateTill;
    List<String> shipmentDocumentNumbers;
    List<String> shipmentVehicleNumbers;
    UUID productId;
    String productName;
    UUID contractId;
    String contractNumber;
    String customsCargoDeclaration;
    String username;
    boolean restricted;
}
