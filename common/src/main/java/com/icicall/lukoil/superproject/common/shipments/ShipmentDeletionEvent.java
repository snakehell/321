package com.icicall.lukoil.superproject.common.shipments;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;

@Value
@Builder
public class ShipmentDeletionEvent {
    String notifyType;
    String number;
    LocalDate date;
    String vehicleNumber;
    String producerName;
    String contract;
    String ccd;
    String shipmentCondition;
    Collection<TransshipmentActData> relatedDocuments;
}
