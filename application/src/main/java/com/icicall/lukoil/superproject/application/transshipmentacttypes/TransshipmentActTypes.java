package com.icicall.lukoil.superproject.application.transshipmentacttypes;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;

public interface TransshipmentActTypes {

    Collection<TransshipmentActType> getAll(@NonNull TransshipmentActTypeSearchCriteria searchCriteria);

    Optional<TransshipmentActType> find(@NonNull TransshipmentActTypeSearchCriteria searchCriteria);
}
