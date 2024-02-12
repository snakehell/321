package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;

import java.time.YearMonth;
import java.util.List;

public interface ActsDistributionInfoQuery {
    List<ActsDistributionInfo> perform(YearMonth month);
}
