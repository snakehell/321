package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface Shipments {

    Optional<Shipment> findByCode(String code);

    List<Shipment> find(@NonNull ShipmentSearchCriteria searchCriteria);

    Collection<Shipment> getAllByTicketCode(String ticketCode);

    Shipment get(@NonNull UUID id);

    boolean hasLinkedTransshipmentActPositions(@NonNull UUID shipmentId);

    Shipment add(Shipment shipment);

    Collection<Shipment> getAll(@NonNull ShipmentSearchCriteria searchCriteria);

    List<DocumentInfo> getDocumentInfo(@NonNull ShipmentSearchCriteria searchCriteria);

    Set<ShipmentDto> checkIfShipmentsWereReceived(Set<UUID> actIds);

    Collection<ShipmentDto> getDeletedShipments(@NonNull Collection<UUID> ids);

    Collection<ShipmentDto> getInvalidTransportEventDates(@NonNull Collection<UUID> ids);

    boolean isTankerChanged(@NonNull UUID shipmentId, Integer tankerId);
}
