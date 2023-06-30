package com.icicall.lukoil.superproject.application.subsoiltracts;

import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface SubsoilTracts {
    Optional<SubsoilTract> findByCode(Integer code);

    SubsoilTract add(SubsoilTract subsoilTract);

    Collection<SubsoilTract> getAll(@NonNull SubsoilTractSearchCriteria searchCriteria);
}
