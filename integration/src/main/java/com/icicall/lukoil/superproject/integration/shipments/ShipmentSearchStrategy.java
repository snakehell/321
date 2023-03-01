package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentSearchStrategy implements EntitySearchStrategy<ShipmentDto, Shipment> {
    ShipmentService service;

    @Override
    public Shipment findCorrespondingEntity(ShipmentDto dto, Status.Builder<Shipment> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
