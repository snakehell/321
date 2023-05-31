package com.icicall.lukoil.superproject.application.businessoperations;

import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;

import java.util.Collection;
import java.util.Optional;

public interface BusinessOperations {

    Optional<BusinessOperation> findByCode(String code);

    Collection<BusinessOperation> getAll();
}
