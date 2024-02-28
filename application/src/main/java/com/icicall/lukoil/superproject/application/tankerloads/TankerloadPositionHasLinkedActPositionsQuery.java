package com.icicall.lukoil.superproject.application.tankerloads;

import lombok.NonNull;

import java.util.UUID;

public interface TankerloadPositionHasLinkedActPositionsQuery {
    boolean perform(@NonNull UUID tankerloadPositionId, @NonNull UUID excludedActId);
}
