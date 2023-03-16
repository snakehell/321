package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementEditor implements EditorController<CargoMovementDto> {
    @Getter
    CargoMovementDto cargoMovement;

    @Override
    public void prepare(CargoMovementDto cargoMovement) {
        this.cargoMovement = cargoMovement;
    }

    @Override
    public void save() {
        throw new UnsupportedOperationException();
    }
}
