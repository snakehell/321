package com.icicall.lukoil.superproject.web.dictionaries.cargoacceptance;

import com.icicall.lukoil.superproject.application.cargoacceptance.CargoAcceptanceTypeService;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeReportDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoAcceptanceTypesManager {

    final CargoAcceptanceTypeService cargoAcceptanceTypeService;
    @Getter
    final Filters filters;

    @Getter
    List<CargoAcceptanceTypeReportDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = cargoAcceptanceTypeService.getReports(filters.toSearchCriteria());
    }

    public CargoAcceptanceTypeDto create() {
        return CargoAcceptanceTypeDto.builder()
                .id(UUID.randomUUID())
                .build();
    }

    public CargoAcceptanceTypeDto get(@NonNull UUID id) {
        return cargoAcceptanceTypeService.get(id);
    }

    public void remove(CargoAcceptanceTypeReportDto cargoAcceptanceType) {
        cargoAcceptanceTypeService.remove(cargoAcceptanceType.getId());
        update();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;
        boolean onlyActive;

        public CargoAcceptanceTypeSearchCriteria toSearchCriteria() {
            return CargoAcceptanceTypeSearchCriteria.builder()
                    .nameTemplate(strip(template))
                    .onlyActive(onlyActive)
                    .build();
        }
    }
}
