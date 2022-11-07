package com.icicall.lukoil.superproject.application.uoms;

import com.icicall.lukoil.superproject.domain.uoms.Uom;

import java.util.Optional;

public interface Uoms {

    Optional<Uom> findByCode(String code);
}
