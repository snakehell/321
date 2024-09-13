package com.icicall.lukoil.superproject.application.cargoacceptance;

import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankerloads.CargoAcceptanceType;
import lombok.NonNull;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

public interface CargoAcceptanceTypes {
    List<CargoAcceptanceType> getAll(@NonNull CargoAcceptanceTypeSearchCriteria searchCriteria);

    CargoAcceptanceType get(@NonNull UUID id);

    CargoAcceptanceType add(CargoAcceptanceType cargoAcceptanceType);

    void remove(@NonNull UUID id);

    boolean isNameUsed(@NonNull UUID excludedId, @NotBlank String name);
}
