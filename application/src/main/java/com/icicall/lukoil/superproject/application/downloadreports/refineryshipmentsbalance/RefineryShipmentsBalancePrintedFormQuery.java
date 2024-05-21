package com.icicall.lukoil.superproject.application.downloadreports.refineryshipmentsbalance;

import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalancePrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalanceSearchCriteria;
import lombok.NonNull;

import java.util.ResourceBundle;

public interface RefineryShipmentsBalancePrintedFormQuery {
    RefineryShipmentsBalancePrintedForm perform(@NonNull RefineryShipmentsBalanceSearchCriteria searchCriteria,
                                                @NonNull ResourceBundle downloadReportBundle);
}
