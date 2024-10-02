package com.icicall.lukoil.superproject.application.downloadreports.linkedplanbatches;

import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesSearchCriteria;
import lombok.NonNull;

public interface LinkedPlanBatchesPrintedFormQuery {
    LinkedPlanBatchesPrintedForm perform(@NonNull LinkedPlanBatchesSearchCriteria searchCriteria);
}
