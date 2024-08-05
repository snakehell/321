package com.icicall.lukoil.superproject.web.cargoacceptancetypes;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.common.web.tankerloads.CargoAcceptanceTypeDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoAcceptanceTypes {

    List<CargoAcceptanceTypeDto> values;

    public CargoAcceptanceTypes(TankerloadService service) {
        this.values = service.getAllCargoAcceptanceTypes();
    }

    public List<CargoAcceptanceTypeDto> getValues() {
        return Collections.unmodifiableList(values);
    }
}
