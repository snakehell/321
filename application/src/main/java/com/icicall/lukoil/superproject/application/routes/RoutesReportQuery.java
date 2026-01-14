package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.common.web.routes.RouteReportDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface RoutesReportQuery {
    List<RouteReportDto> perform(@NonNull RouteSearchCriteria searchCriteria);
}
