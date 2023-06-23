package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface PlanBatchRequestHistoryQuery {

    List<RequestHistory> perform(@NotNull Integer planBatchId);
}
