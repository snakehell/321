package com.icicall.lukoil.superproject.application.cargoflows;

import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.cargoflows.CargoFlow;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface CargoFlows {
    CargoFlow add(CargoFlow cargoFlow);

    Collection<CargoFlow> getAll(@NonNull CargoFlowSearchCriteria searchCriteria);

    CargoFlow get(UUID id);

    Optional<CargoFlow> findSingle(@NonNull CargoFlowSearchCriteria searchCriteria);
}
