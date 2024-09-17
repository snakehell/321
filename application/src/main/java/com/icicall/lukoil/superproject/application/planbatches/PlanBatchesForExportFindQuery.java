package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchExportDto;
import lombok.NonNull;

import java.util.List;

public interface PlanBatchesForExportFindQuery {
    List<PlanBatchExportDto> perform(@NonNull List<Integer> planBatchIds,
                                     List<TransferStatus> transferStatuses);
}
