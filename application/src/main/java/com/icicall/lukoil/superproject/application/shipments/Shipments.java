package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface Shipments {

    Optional<Shipment> findByCode(String code);

    Collection<Shipment> getAllByTicketCode(String ticketCode);

    Shipment add(Shipment shipment);

    void remove(Shipment shipment);

    Collection<Shipment> getAll(@NonNull ShipmentSearchCriteria searchCriteria);
}
