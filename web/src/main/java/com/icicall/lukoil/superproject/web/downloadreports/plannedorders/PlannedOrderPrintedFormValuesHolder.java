package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderReportDto;
import lombok.Value;

import java.util.Collection;

@Value
public class PlannedOrderPrintedFormValuesHolder {
    PlannedOrderDto plannedOrder;
    Collection<PlannedOrderReportDto> reports;
    ExternalDescriptionsMatchingHelper matchingHelper;
}
