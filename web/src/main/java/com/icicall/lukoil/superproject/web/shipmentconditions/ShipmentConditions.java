package com.icicall.lukoil.superproject.web.shipmentconditions;

import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentConditions {
    List<ShipmentConditionDto> allValues;
    List<ShipmentConditionDto> visibleValues;

    public ShipmentConditions(ShipmentConditionService service) {
        this.allValues = service.getAll();
        this.visibleValues = buildVisibleFromValues(this.allValues);
    }

    private List<ShipmentConditionDto> buildVisibleFromValues(List<ShipmentConditionDto> values) {
        return values.stream()
                .filter(ShipmentConditionDto::isVisible)
                .sorted(Comparator.comparing(ShipmentConditionDto::getName))
                .collect(toList());
    }

    public List<ShipmentConditionDto> getAllValues() {
        return Collections.unmodifiableList(allValues);
    }

    public List<ShipmentConditionDto> getVisibleValues() {
        return Collections.unmodifiableList(visibleValues);
    }

    public ShipmentConditionDto getByCode(String code) {
        return getAllValues().stream()
                .filter(sc -> sc.getCode().equals(code))
                .findAny()
                .orElseThrow();
    }

    public List<ShipmentConditionDto> getValuesByTransshipmentActType(TransshipmentActTypeDto actType) {
        if (actType == null) {
            return Collections.emptyList();
        }

        return visibleValues.stream()
                .filter(s -> actType.getShipmentConditions().contains(s))
                .collect(Collectors.toUnmodifiableList());
    }
}
