package com.icicall.lukoil.superproject.application.supplydirections;

import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;

import java.util.Optional;

public interface SupplyDirections {

    Optional<SupplyDirection> findByCode(String code);

    SupplyDirection add(SupplyDirection supplyDirection);
}
