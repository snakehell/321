package com.icicall.lukoil.superproject.application.supplyconditions;

import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;

import java.util.Optional;

public interface SupplyConditions {

    Optional<SupplyCondition> findByCode(String code);

    SupplyCondition add(SupplyCondition supplyCondition);
}
