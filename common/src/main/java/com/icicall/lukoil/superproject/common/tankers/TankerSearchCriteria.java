package com.icicall.lukoil.superproject.common.tankers;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TankerSearchCriteria {
    String template;
    String name;
    String subSubType;
    @Builder.Default
    boolean onlyActive = true;
    Boolean draft;
    Integer imo;
    Integer id;
}
