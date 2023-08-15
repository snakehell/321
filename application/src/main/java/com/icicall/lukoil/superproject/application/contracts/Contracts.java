package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface Contracts {

    Optional<Contract> findByCode(String code);

    Contract add(Contract contract);

    Contract get(UUID id);

    ContractPosition getPosition(UUID id);

    Collection<Contract> getAll(@NonNull ContractSearchCriteria contractSearchCriteria);
}
