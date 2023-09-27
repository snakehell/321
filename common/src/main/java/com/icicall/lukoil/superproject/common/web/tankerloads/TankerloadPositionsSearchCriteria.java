package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TankerloadPositionsSearchCriteria {
    TankerDto tanker;
    RouteNodeDto transshipmentPoint;
    Integer planBatchId;
    Boolean initial;
}
