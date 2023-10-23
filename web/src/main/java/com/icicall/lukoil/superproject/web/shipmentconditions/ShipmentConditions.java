package com.icicall.lukoil.superproject.web.shipmentconditions;

import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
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

    public ShipmentConditionDto getByCode(String code) {
        return getAllValues().stream()
                .filter(sc -> sc.getCode().equals(code))
                .findAny()
                .orElseThrow();
    }

    private List<ShipmentConditionDto> getValuesWithAddition(@NonNull List<ShipmentConditionDto> shipmentConditions,
                                                             ShipmentConditionDto shipmentCondition) {

        if (shipmentCondition != null && !shipmentConditions.contains(shipmentCondition)) {
            List<ShipmentConditionDto> values = new ArrayList<>(shipmentConditions);
            values.add(shipmentCondition);
            values.sort(Comparator.comparing(ShipmentConditionDto::getName));

            return Collections.unmodifiableList(values);
        }

        return shipmentConditions;
    }

    public List<ShipmentConditionDto> getVisibleValuesWithAddition(ShipmentConditionDto shipmentCondition) {
        return getValuesWithAddition(visibleValues, shipmentCondition);
    }

    public List<ShipmentConditionDto> getValuesByTransshipmentActType(TransshipmentActTypeDto actType) {
        if (actType == null) {
            return Collections.emptyList();
        }

        return visibleValues.stream()
                .filter(s -> actType.getShipmentConditions().contains(s))
                .collect(Collectors.toUnmodifiableList());
    }

    public List<ShipmentConditionDto> getValuesByTransshipmentActTypeWithAddition(
            TransshipmentActTypeDto actType, ShipmentConditionDto shipmentCondition) {

        List<ShipmentConditionDto> valuesByActType = getValuesByTransshipmentActType(actType);
        return getValuesWithAddition(valuesByActType, shipmentCondition);
    }
}
