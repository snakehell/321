package com.icicall.lukoil.superproject.application.supplydirections;

import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface SupplyDirections {

    Optional<SupplyDirection> findByCode(String code);

    SupplyDirection add(SupplyDirection supplyDirection);

    Collection<SupplyDirection> getAll(@NonNull SupplyDirectionSearchCriteria searchCriteria);

    SupplyDirection get(UUID id);
}
