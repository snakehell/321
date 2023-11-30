package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentService {
    Shipments shipments;
    ShipmentMapper mapper;

    public Optional<Shipment> findByCode(String code) {
        return shipments.findByCode(code);
    }

    public Collection<Shipment> getAllByTicketCode(String ticketCode) {
        return shipments.getAllByTicketCode(ticketCode);
    }

    public List<ShipmentDto> getAll(@NonNull ShipmentSearchCriteria searchCriteria) {
        return shipments.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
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

    public Set<ShipmentDto> checkIfShipmentsWereReceived(Set<UUID> actIds) {
        return shipments.checkIfShipmentsWereReceived(actIds);
    }

}
