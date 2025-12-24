package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.application.oildensitymassconversiontables.OilDensityMassConversionTableService;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTableDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.Optional;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilDensityMassConversionTables {
    List<OilDensityMassConversionTableDto> values;

    public OilDensityMassConversionTables(OilDensityMassConversionTableService service) {
        values = service.getAll();
    }

    public Optional<OilDensityMassConversionTableDto> findByCode(@NonNull String code) {
        return values.stream()
                .filter(o -> code.equals(o.getCode()))
                .findFirst();
    }
}
