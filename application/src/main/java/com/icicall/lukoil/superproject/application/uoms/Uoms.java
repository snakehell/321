package com.icicall.lukoil.superproject.application.uoms;

import com.icicall.lukoil.superproject.common.web.uoms.UomSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface Uoms {

    Optional<Uom> findByCode(String code);

    Collection<Uom> getAll(@NonNull UomSearchCriteria searchCriteria);
}
