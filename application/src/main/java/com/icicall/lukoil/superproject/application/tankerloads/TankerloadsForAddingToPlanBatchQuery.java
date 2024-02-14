package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.planbatches.TankerloadsForAddingToPlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import lombok.NonNull;

import java.util.List;

public interface TankerloadsForAddingToPlanBatchQuery {
    List<Tankerload> perform(@NonNull TankerloadsForAddingToPlanBatchSearchCriteria searchCriteria);
}
