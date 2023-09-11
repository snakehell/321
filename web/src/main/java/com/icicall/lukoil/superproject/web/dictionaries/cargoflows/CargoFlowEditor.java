package com.icicall.lukoil.superproject.web.dictionaries.cargoflows;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoFlowEditor implements EditorController<CargoFlowDto> {

    final CargoFlowService cargoFlowService;

    @Getter
    CargoFlowDto cargoFlow;

    @Override
    public void prepare(CargoFlowDto cargoFlowDto) {
        this.cargoFlow = cargoFlowDto;
    }

    @Override
    public void save() {
        cargoFlowService.save(cargoFlow);
    }
}
