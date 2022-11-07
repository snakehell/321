package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.domain.contracts.Contract;

import java.util.Optional;

public interface Contracts {

    Optional<Contract> findByCode(String code);

    Contract add(Contract contract);
}
