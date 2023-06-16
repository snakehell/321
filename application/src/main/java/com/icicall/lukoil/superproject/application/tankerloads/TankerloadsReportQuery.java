package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface TankerloadsReportQuery {

    List<TankerloadReportDto> perform(@NotNull SearchCriteria searchCriteria);
}
