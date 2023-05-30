package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateTransshipmentActPopup implements Serializable {
    @Getter
    @Setter
    Operation operation;

    @Getter
    @Setter
    ShipmentConditionDto shipmentCondition;

    @Getter
    @Setter
    CargoType cargoType;

    public boolean prepare() {
        cargoType = null;
        shipmentCondition = null;

        return true;
    }

    public TransshipmentActDto createAct() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('createTransshipmentActPopup')).close();");

        return TransshipmentActDto.builder()
                .id(UUID.randomUUID())
                .date(LocalDate.now())
                .operation(operation)
                .cargoType(cargoType)
                .shipmentCondition(shipmentCondition)
                .build();
    }
}
