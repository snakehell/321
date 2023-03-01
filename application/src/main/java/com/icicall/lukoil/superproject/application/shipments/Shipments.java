package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;

import java.util.Collection;
import java.util.Optional;

public interface Shipments {

    Optional<Shipment> findByCode(String code);

    Collection<Shipment> getAllByTicketCode(String ticketCode);

    Shipment add(Shipment shipment);

    void remove(Shipment shipment);
}
