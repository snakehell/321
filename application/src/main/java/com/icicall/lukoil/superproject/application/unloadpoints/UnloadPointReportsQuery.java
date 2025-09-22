package com.icicall.lukoil.superproject.application.unloadpoints;

import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointReportDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface UnloadPointReportsQuery {
    List<UnloadPointReportDto> perform(@NonNull UnloadPointSearchCriteria searchCriteria);
}
