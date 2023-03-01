package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import lombok.NonNull;

import java.util.Collection;

public interface Tankers {

    Tanker add(Tanker tanker);

    Tanker get(Integer id);

    Collection<Tanker> getAll(@NonNull SearchCriteria searchCriteria);
}
