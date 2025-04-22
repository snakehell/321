package com.icicall.lukoil.superproject.application.transshipmentacts.actslinkage;

import lombok.NonNull;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface HeadPositionsRemainsQuery {
    Map<UUID, BigDecimal> perform(@NonNull Collection<UUID> positionIds, @NonNull BigDecimal lossCoefficient);
}
