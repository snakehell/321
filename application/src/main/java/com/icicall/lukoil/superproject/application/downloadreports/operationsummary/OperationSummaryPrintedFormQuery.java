package com.icicall.lukoil.superproject.application.downloadreports.operationsummary;

import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummarySearchCriteria;
import lombok.NonNull;

public interface OperationSummaryPrintedFormQuery {
    OperationSummaryPrintedForm perform(@NonNull OperationSummarySearchCriteria searchCriteria);
}
