package com.icicall.lukoil.superproject.web.cargoacceptance;

import com.icicall.lukoil.superproject.application.cargoacceptance.CargoAcceptanceTypeService;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AvailableCargoAcceptanceTypes {

    List<CargoAcceptanceTypeDto> values;

    public AvailableCargoAcceptanceTypes(CargoAcceptanceTypeService service) {
        this.values = service.getAll(CargoAcceptanceTypeSearchCriteria.builder()
                .onlyActive(true)
                .build());
    }

    public List<CargoAcceptanceTypeDto> getValues() {
        return Collections.unmodifiableList(values);
    }

    public CargoAcceptanceTypeDto getDefaultValue() {
        return values.size() == 1
                ? values.get(0)
                : null;
    }
}
