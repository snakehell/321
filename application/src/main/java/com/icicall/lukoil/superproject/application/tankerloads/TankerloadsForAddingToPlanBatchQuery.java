package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;

import java.util.List;

public interface TankerloadsForAddingToPlanBatchQuery {
    List<Tankerload> perform(PlanBatchDto planBatch);
}
