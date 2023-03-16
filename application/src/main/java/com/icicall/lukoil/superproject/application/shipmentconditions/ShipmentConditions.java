package com.icicall.lukoil.superproject.application.shipmentconditions;

import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;

import java.util.Collection;
import java.util.Optional;

public interface ShipmentConditions {

    Optional<ShipmentCondition> findByCode(String code);

    Collection<ShipmentCondition> getAll();
}
