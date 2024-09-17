package com.icicall.lukoil.superproject.application.freightconditions;

import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionReportDto;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionsSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface FreightConditionReportQuery {

    List<FreightConditionReportDto> perform(@NonNull FreightConditionsSearchCriteria searchCriteria);
}
