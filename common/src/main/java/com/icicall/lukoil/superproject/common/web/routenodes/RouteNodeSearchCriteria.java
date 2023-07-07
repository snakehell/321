package com.icicall.lukoil.superproject.common.web.routenodes;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class RouteNodeSearchCriteria {
    /**
     * Используется для исключения Транспортного узла при выборке, который связан с контрагентом.
     */
    UUID excludableCounterpartyId;
    String nameOrKnoteTemplate;
    String code;
}
