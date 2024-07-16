package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfoSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface ActsDistributionInfoQuery {
    List<ActsDistributionInfo> perform(@NonNull ActsDistributionInfoSearchCriteria searchCriteria);
}
