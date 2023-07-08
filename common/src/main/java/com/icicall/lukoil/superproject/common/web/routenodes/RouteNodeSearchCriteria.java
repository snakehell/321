package com.icicall.lukoil.superproject.common.web.routenodes;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class RouteNodeSearchCriteria {
    /**
     * Используется для исключения Транспортных узлов при выборке, которые связаны с указанным контрагентом.
     */
    UUID excludableCounterpartyRouteNodes;
    String nameOrKnoteTemplate;
    String code;
}
