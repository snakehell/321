package com.icicall.lukoil.superproject.application.subsoiltracts;

import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;

import java.util.Optional;

public interface SubsoilTracts {
    Optional<SubsoilTract> findByCode(Integer code);

    SubsoilTract add(SubsoilTract subsoilTract);
}
