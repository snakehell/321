package com.icicall.lukoil.superproject.application.downloadreports.masstransferact;

import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActSearchCriteria;
import lombok.NonNull;

public interface MassTransferActPrintedFormQuery {
    MassTransferActPrintedForm perform(@NonNull MassTransferActSearchCriteria searchCriteria);
}
