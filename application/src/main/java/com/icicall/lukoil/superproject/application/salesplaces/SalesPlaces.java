package com.icicall.lukoil.superproject.application.salesplaces;

import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;

import java.util.Optional;

public interface SalesPlaces {
    Optional<SalesPlace> findByCode(String code);

    SalesPlace save(SalesPlace entity);
}
