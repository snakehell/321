package com.icicall.lukoil.superproject.application.responsiblepersons;

import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonReportDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface ResponsiblePersonsReportQuery {
    List<ResponsiblePersonReportDto> perform(@NotNull ResponsiblePersonsSearchCriteria searchCriteria);
}
