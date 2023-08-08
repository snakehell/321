package com.icicall.lukoil.superproject.common.web.routenodes;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CounterpartyLinkSearchCondition implements Serializable {
    /**
     * Id контрагента, с которым связаны транспортные узлы.
     */
    UUID counterpartyId;

    /**
     * Используется для исключения(false) или для выборки(true) транспортных узлов.
     */
    boolean addable;

    public static CounterpartyLinkSearchCondition buildExcludableCondition(@NonNull UUID counterpartyId) {
        return new CounterpartyLinkSearchCondition(counterpartyId, false);
    }

    public static CounterpartyLinkSearchCondition buildIncludableCondition(@NonNull UUID counterpartyId) {
        return new CounterpartyLinkSearchCondition(counterpartyId, true);
    }
}
