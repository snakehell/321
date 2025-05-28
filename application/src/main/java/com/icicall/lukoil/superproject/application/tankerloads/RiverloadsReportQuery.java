package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadReportDto;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface RiverloadsReportQuery {
    List<RiverloadReportDto> perform(@NonNull RiverloadSearchCriteria searchCriteria);
}
