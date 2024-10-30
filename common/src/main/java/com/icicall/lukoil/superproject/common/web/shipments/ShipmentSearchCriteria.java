package com.icicall.lukoil.superproject.common.web.shipments;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class ShipmentSearchCriteria {
    UUID destinationStationId;
    String destinationStationName;
    UUID refineryId;
    String refineryName;
    UUID materialTechnicalResourceId;
    String materialTechnicalResourceName;
    UUID shipmentConditionId;
    String vehicleNumber;
    String shippingDocumentNumber;
    LocalDate shipmentDateSince;
    LocalDate shipmentDateTill;
    String shipmentRequest;
    Collection<UUID> ids;
    String code;
    String username;
    Boolean drainVolumeExist;
    LocalDate drainDateTill;
    String customsCargoDeclaration;
    UUID actId;
    String actNumber;
}
