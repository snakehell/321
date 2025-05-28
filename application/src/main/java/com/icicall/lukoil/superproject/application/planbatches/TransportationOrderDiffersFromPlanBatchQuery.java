package com.icicall.lukoil.superproject.application.planbatches;

import lombok.NonNull;

import java.util.UUID;

public interface TransportationOrderDiffersFromPlanBatchQuery {
    boolean perform(@NonNull Integer planBatchId, @NonNull UUID transportationOrderId);
}
