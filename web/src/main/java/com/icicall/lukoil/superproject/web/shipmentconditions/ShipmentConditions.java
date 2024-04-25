package com.icicall.lukoil.superproject.web.shipmentconditions;

import com.icicall.ideal.portal.spring.core.user.User;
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
    List<ShipmentConditionDto> allVisibleValues;
    List<ShipmentConditionDto> availableVisibleValues;

    public ShipmentConditions(ShipmentConditionService service, User currentUser) {
        List<ShipmentConditionDto> allAvailableValues = service
                .getAvailableShipmentCondition(currentUser.getUsername());
        this.allValues = service.getAll();

        this.allVisibleValues = buildVisibleFromValues(this.allValues);
        this.availableVisibleValues = buildVisibleFromValues(allAvailableValues);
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

    public List<ShipmentConditionDto> getAvailableVisibleValues() {
        return Collections.unmodifiableList(availableVisibleValues);
    }

    public List<ShipmentConditionDto> getAllVisibleValues() {
        return Collections.unmodifiableList(allVisibleValues);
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

        return availableVisibleValues.stream()
                .filter(s -> actType.getShipmentConditions().contains(s))
                .collect(Collectors.toUnmodifiableList());
    }
}
