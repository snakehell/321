package com.icicall.lukoil.superproject.application.downloadreports.exportsummary;

import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummarySearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface ExportSummaryPrintedFormQuery {
    List<ExportSummaryPrintedForm.ExportDeal> perform(@NonNull ExportSummarySearchCriteria searchCriteria);
}
