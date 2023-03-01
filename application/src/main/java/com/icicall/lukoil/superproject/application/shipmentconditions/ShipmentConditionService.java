package com.icicall.lukoil.superproject.application.shipmentconditions;

import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentConditionService {
    ShipmentConditions shipmentConditions;

    public Optional<ShipmentCondition> findByCode(String code) {
        return shipmentConditions.findByCode(code);
    }
}
