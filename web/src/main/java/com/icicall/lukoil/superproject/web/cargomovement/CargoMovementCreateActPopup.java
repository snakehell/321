package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.DocumentType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementCreateActPopup implements Serializable {
    @Getter
    @Setter
    DocumentType documentType;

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

    public CargoMovementDto createAct() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('cargoMovementCreateActPopup')).close();");

        return CargoMovementDto.builder()
                .id(UUID.randomUUID())
                .documentType(documentType)
                .cargoType(cargoType)
                .shipmentCondition(shipmentCondition)
                .planBatches(new ArrayList<>())
                .build();
    }
}
