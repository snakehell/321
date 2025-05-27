package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPlanningDataDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.NonNull;

import java.time.YearMonth;
import java.util.Collection;
import java.util.List;

public interface PlanBatchesPlanningDataQuery {

    List<PlanBatchPlanningDataDto> perform(@NonNull YearMonth period,
                                           @NonNull Collection<RouteNodeDto> departurePoints,
                                           @NonNull Collection<CounterpartyDto> producers,
                                           String username);
}
