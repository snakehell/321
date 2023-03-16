package com.icicall.lukoil.superproject.common.web.routenodes;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RouteNodeSearchCriteria {
    String nameOrKnoteTemplate;
    String code;
}
