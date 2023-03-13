package com.icicall.lukoil.superproject.application.oiltypes;

import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;

import java.util.Optional;

public interface OilTypes {
    Optional<OilType> findByCode(String code);

    OilType add(OilType oilType);
}
