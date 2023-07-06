package com.icicall.lukoil.superproject.common.web.counterparties.routenodes;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class CounterpartyRouteNodeLinkerSearchCriteria {
    UUID counterpartyId;
    String nameOrKnoteTemplate;
    String code;
}
