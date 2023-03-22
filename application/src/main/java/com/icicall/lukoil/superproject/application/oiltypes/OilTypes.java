package com.icicall.lukoil.superproject.application.oiltypes;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface OilTypes {
    Optional<OilType> findByCode(String code);

    OilType add(OilType oilType);

    Collection<OilType> getAll(@NonNull OilTypeSearchCriteria searchCriteria);
}
