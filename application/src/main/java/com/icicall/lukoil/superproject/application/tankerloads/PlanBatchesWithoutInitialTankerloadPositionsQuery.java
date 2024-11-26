package com.icicall.lukoil.superproject.application.tankerloads;

import lombok.NonNull;

import java.util.Collection;

public interface PlanBatchesWithoutInitialTankerloadPositionsQuery {
    Collection<Integer> perform(@NonNull Collection<Integer> planBatchIds);
}
