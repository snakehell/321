package com.icicall.lukoil.superproject.common.web.unloadpoints;

import lombok.Builder;
import lombok.Value;

import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class UnloadPointSearchCriteria {
    String nameTemplate;
    Collection<UUID> ids;
    @Builder.Default
    boolean onlyActive = true;
}
