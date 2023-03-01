package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentService {
    Shipments shipments;

    public Optional<Shipment> findByCode(String code) {
        return shipments.findByCode(code);
    }

    public Collection<Shipment> getAllByTicketCode(String ticketCode) {
        return shipments.getAllByTicketCode(ticketCode);
    }

    @Transactional
    public Shipment save(Shipment shipment) {
        return shipments.add(shipment);
    }

    @Transactional
    public void removeByCode(@NonNull String code) {
        Optional<Shipment> entityByCode = findByCode(code);
        entityByCode.ifPresent(shipments::remove);
    }

    @Transactional
    public void removeByTicketCode(@NonNull String ticketCode) {
        getAllByTicketCode(ticketCode)
                .forEach(shipments::remove);
    }
}
