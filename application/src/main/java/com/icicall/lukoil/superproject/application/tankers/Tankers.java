package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface Tankers {

    Tanker add(Tanker tanker);

    Tanker get(Integer id);

    Optional<Tanker> find(@NonNull TankerSearchCriteria searchCriteria);

    Collection<Tanker> getAll(@NonNull TankerSearchCriteria searchCriteria);
}
