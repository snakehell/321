package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.transshipmentacts.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDto;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface TransshipmentActIntegrationReportQuery {

    List<TransshipmentActPositionDto> perform(@NotNull SearchCriteria searchCriteria);
}
