package com.icicall.lukoil.superproject.application.shipmentconditions;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface ShipmentConditions {

    Optional<ShipmentCondition> findByCode(String code);

    Optional<ShipmentCondition> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging);

    Collection<ShipmentCondition> getAll();

    Collection<ShipmentCondition> getAllWithRestrictions(@NonNull String username);

    ShipmentCondition get(UUID id);
}
