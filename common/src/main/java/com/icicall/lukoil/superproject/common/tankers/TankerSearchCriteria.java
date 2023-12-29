package com.icicall.lukoil.superproject.common.tankers;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TankerSearchCriteria {
    String name;
    String imo;
    String mmsi;
    String subSubType;
    @Builder.Default
    boolean onlyActive = true;
    Boolean draft;
    Integer imo;
    Integer id;
}
