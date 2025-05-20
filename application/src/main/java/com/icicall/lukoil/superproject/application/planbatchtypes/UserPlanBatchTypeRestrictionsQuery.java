package com.icicall.lukoil.superproject.application.planbatchtypes;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;

import java.util.List;

public interface UserPlanBatchTypeRestrictionsQuery {

    List<PlanBatchType> perform(String username);
}
