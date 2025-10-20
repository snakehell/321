package com.icicall.lukoil.superproject.common.web.counterparties;

import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowRestriction;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.util.List;
import java.util.UUID;

@Value
@Builder
public class CounterpartySearchCriteria {
    String nameTemplate;
    /**
     * Признак поиска по актуальным данным наименования.
     */
    @Builder.Default
    boolean searchByActiveName = true;
    String code;
    @Singular
    List<Role> roles;
    List<UUID> ids;
    String username;
    boolean restricted;
    boolean onlyUsedSign;
    CargoFlowRestriction cargoFlowRestriction;
}
