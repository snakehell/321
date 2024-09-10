package com.icicall.lukoil.superproject.application.buyerrequirements;

import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementReportDto;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface BuyerRequirementReportQuery {
    List<BuyerRequirementReportDto> perform(@NonNull BuyerRequirementSearchCriteria searchCriteria);
}
