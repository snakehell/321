package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface Tankers {

    Tanker add(Tanker tanker);

    Tanker get(Integer id);

    Optional<Tanker> find(@NonNull SearchCriteria searchCriteria);

    Collection<Tanker> getAll(@NonNull SearchCriteria searchCriteria);
}
