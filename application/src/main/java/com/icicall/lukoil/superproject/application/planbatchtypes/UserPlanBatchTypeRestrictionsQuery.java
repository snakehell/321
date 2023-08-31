package com.icicall.lukoil.superproject.application.planbatchtypes;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;

import javax.validation.constraints.NotBlank;
import java.util.List;

public interface UserPlanBatchTypeRestrictionsQuery {

    List<PlanBatchType> perform(@NotBlank String username);
}
