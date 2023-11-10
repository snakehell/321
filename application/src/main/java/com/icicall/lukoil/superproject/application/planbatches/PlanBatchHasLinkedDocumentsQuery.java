package com.icicall.lukoil.superproject.application.planbatches;

import javax.validation.constraints.NotNull;

public interface PlanBatchHasLinkedDocumentsQuery {

    boolean perform(@NotNull Integer planBatchId);
}
