package com.icicall.lukoil.superproject.application.salesplaces;

import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface SalesPlaces {
    Optional<SalesPlace> findByCode(String code);

    SalesPlace save(SalesPlace entity);

    SalesPlace get(UUID id);

    Collection<SalesPlace> getAll(@NonNull SalesPlaceSearchCriteria searchCriteria);
}
