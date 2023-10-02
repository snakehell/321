package com.icicall.lukoil.superproject.application.transshipmentacttypes;

import com.icicall.lukoil.superproject.common.web.transshipmentacttypes.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import lombok.NonNull;

import java.util.Collection;

public interface TransshipmentActTypes {

    Collection<TransshipmentActType> getAll(@NonNull TransshipmentActTypeSearchCriteria searchCriteria);
}
