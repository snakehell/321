package com.icicall.lukoil.superproject.application.salesplace;

import com.icicall.lukoil.superproject.domain.main.salesplace.SalesPlace;

import java.util.Optional;

public interface SalesPlaces {
    Optional<SalesPlace> findByCode(String code);

    SalesPlace save(SalesPlace entity);
}
