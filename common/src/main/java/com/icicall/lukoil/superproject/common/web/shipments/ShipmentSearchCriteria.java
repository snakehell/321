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
    Integer tankerImo;
    String shippingDocumentNumber;
    LocalDate shipmentDate;
    LocalDate shipmentDateSince;
    LocalDate shipmentDateTill;
    LocalDate shipmentDateAfter;
    String shipmentRequest;
    Collection<UUID> ids;
    String code;
    boolean restricted;
    String username;
    Boolean drainVolumeExist;
    LocalDate drainDateTill;
    String customsCargoDeclaration;
    UUID actId;
    String actNumber;
    boolean onlyActive;
    /**
     * Признак для фильтрации первичных отгрузок.
     * <ul>
     *   <li><code>true</code> - Отображаются отгрузки c заполненным узлом операции и пунктом назначения.</li>
     *   <li><code>false</code> - Отображаются все отгрузки.</li>
     * </ul>
     */
    boolean filledTransshipmentStations;
}
