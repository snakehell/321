package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentConditionFilterConverter implements WorkplaceFilterConverter<ShipmentConditionDto> {

    ShipmentConditionService service;

    @Override
    public String convertToRaw(ShipmentConditionDto shipmentCondition) {
        return shipmentCondition != null
                ? shipmentCondition.getId().toString()
                : null;
    }

    @Override
    public ShipmentConditionDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
