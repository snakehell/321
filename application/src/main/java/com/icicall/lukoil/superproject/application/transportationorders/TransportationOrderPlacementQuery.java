package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlacementOrderSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlanBatchOrderPlacementDto;

import java.util.List;

public interface TransportationOrderPlacementQuery {
    List<PlanBatchOrderPlacementDto> perform(PlacementOrderSearchCriteria searchCriteria);
}
