package com.icicall.lukoil.superproject.application.planbatches;

import lombok.NonNull;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

public interface PlanBatchShippedGostVolumesQuery {
    Map<Integer, BigDecimal> perform(@NonNull Collection<Integer> planBatchIds);
}
