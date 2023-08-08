package com.icicall.lukoil.superproject.application.supplyconditions;

import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface SupplyConditions {

    Optional<SupplyCondition> findByCode(String code);

    SupplyCondition add(SupplyCondition supplyCondition);

    Collection<SupplyCondition> getAll(@NonNull SupplyConditionSearchCriteria searchCriteria);

    SupplyCondition get(UUID id);
}
