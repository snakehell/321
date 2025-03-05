package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.domain.main.inventories.ShortageAllocation;
import lombok.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface ShortageAllocations {
    Collection<ShortageAllocation> getAllocationsByTransshipmentActPositionIds(@NonNull Collection<UUID> positionIds);
}
