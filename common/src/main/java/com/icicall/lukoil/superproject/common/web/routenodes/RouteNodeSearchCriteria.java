package com.icicall.lukoil.superproject.common.web.routenodes;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RouteNodeSearchCriteria {
    /**
     * Используется для исключения(boolean addable = false) или для выборки(boolean addable = true).
     * Транспортных узлов, связанных с выбранным контрагентом.
     */
    CounterpartyLinkSearchCondition counterpartyLinkSearchCondition;
    String nameOrKnoteTemplate;
    String code;
}
