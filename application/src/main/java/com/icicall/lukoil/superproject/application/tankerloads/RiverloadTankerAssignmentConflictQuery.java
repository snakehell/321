package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import lombok.NonNull;

public interface RiverloadTankerAssignmentConflictQuery {
    boolean perform(@NonNull RiverloadSearchCriteria searchCriteria);
}
