package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.CargoFlowsForDestinationPointsMatchingParam;
import lombok.NonNull;

import java.util.Collection;
import java.util.List;

public interface CargoFlowsForPlannedOrderDestinationPointsMatchingQuery {
    Collection<CargoFlowDto> perform(@NonNull List<CargoFlowsForDestinationPointsMatchingParam> params);
}
