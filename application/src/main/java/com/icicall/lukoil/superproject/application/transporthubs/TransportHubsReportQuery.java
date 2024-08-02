package com.icicall.lukoil.superproject.application.transporthubs;

import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubReportDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubsSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface TransportHubsReportQuery {
    List<TransportHubReportDto> perform(@NotNull TransportHubsSearchCriteria searchCriteria);
}
