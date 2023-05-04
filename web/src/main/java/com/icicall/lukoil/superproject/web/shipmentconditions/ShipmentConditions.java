package com.icicall.lukoil.superproject.web.shipmentconditions;

import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentConditions {
    List<ShipmentConditionDto> values;

    public ShipmentConditions(ShipmentConditionService service) {
        this.values = service.getAll();
        this.values.sort(Comparator.comparing(ShipmentConditionDto::getName));
    }

    public List<ShipmentConditionDto> getValues() {
        return Collections.unmodifiableList(values);
    }
}
