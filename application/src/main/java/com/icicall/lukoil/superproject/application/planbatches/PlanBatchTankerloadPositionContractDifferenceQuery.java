package com.icicall.lukoil.superproject.application.planbatches;

import lombok.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PlanBatchTankerloadPositionContractDifferenceQuery {
    List<Integer> perform(@NonNull Collection<UUID> tankerloadIds, @NonNull Integer planBatchId, UUID contractId);
}
