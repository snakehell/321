package com.icicall.lukoil.superproject.application.inventories;

import lombok.NonNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface AvailableSurplusVolumeFindQuery {
    BigDecimal perform(@NonNull UUID inventoryPositionId, @NonNull List<UUID> excludedActPositionIds);
}
