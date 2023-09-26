package com.icicall.lukoil.superproject.web.shipmentconditions;

import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentConditions {
    List<ShipmentConditionDto> allValues;
    List<ShipmentConditionDto> visibleValues;

    public ShipmentConditions(ShipmentConditionService service) {
        this.allValues = service.getAll();
        this.allValues.sort(Comparator.comparing(ShipmentConditionDto::getName));

        this.visibleValues = this.allValues.stream()
                .filter(ShipmentConditionDto::isVisible)
                .collect(toList());
        this.visibleValues.sort(Comparator.comparing(ShipmentConditionDto::getName));
    }

    public List<ShipmentConditionDto> getAllValues() {
        return Collections.unmodifiableList(allValues);
    }

    public List<ShipmentConditionDto> getVisibleValues() {
        return Collections.unmodifiableList(visibleValues);
    }

    public List<ShipmentConditionDto> getVisibleValuesWithAddition(ShipmentConditionDto shipmentCondition) {
        if (shipmentCondition != null && !visibleValues.contains(shipmentCondition)) {
            List<ShipmentConditionDto> values = new ArrayList<>(visibleValues);
            values.add(shipmentCondition);
            values.sort(Comparator.comparing(ShipmentConditionDto::getName));

            return Collections.unmodifiableList(values);
        }

        return getVisibleValues();
    }

    public ShipmentConditionDto getByCode(String code) {
        return getAllValues().stream()
                .filter(sc -> sc.getCode().equals(code))
                .findAny()
                .orElseThrow();
    }
}
