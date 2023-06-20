package com.icicall.lukoil.superproject.application.downloadreports.transportationorderplacements;

import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.OrderPlacementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;

import java.util.List;

public interface TransportationOrderPlacementQuery {
    List<PlanBatchOrderPlacementDto> perform(OrderPlacementSearchCriteria searchCriteria);
}
