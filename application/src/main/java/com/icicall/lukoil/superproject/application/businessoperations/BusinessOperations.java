package com.icicall.lukoil.superproject.application.businessoperations;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import lombok.NonNull;

import java.util.Collection;

public interface BusinessOperations {

    Collection<BusinessOperation> getAll(@NonNull BusinessOperationSearchCriteria searchCriteria);
}
