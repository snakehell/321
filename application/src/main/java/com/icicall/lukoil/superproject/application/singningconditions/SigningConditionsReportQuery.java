package com.icicall.lukoil.superproject.application.singningconditions;

import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionReportDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionsSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface SigningConditionsReportQuery {
    List<SigningConditionReportDto> perform(@NonNull SigningConditionsSearchCriteria searchCriteria);
}
