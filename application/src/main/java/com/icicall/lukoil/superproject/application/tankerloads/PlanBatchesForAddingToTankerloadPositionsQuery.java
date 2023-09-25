package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;

import java.util.List;

public interface PlanBatchesForAddingToTankerloadPositionsQuery {
    List<PlanBatch> perform(LoadingInstructionDto loadingInstruction);
}
