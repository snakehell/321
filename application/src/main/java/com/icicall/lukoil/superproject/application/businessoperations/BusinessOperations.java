package com.icicall.lukoil.superproject.application.businessoperations;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;

import java.util.Collection;
import java.util.UUID;

public interface BusinessOperations {

    Collection<BusinessOperation> getAllByPlanBatchType(PlanBatchType planBatchType);

    BusinessOperation get(UUID id);

    Collection<BusinessOperation> getAll();
}
