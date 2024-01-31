package com.icicall.lukoil.superproject.common.web.shipments;

import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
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
    ShipmentConditionDto shipmentCondition;
    String vehicleNumber;
    String shippingDocumentNumber;
    LocalDate shipmentDateSince;
    LocalDate shipmentDateTill;
    String shipmentRequest;
    Collection<UUID> ids;
    String code;
    String username;
}
