package com.icicall.lukoil.superproject.application.planbatchtypes;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchTypeService {
    UserPlanBatchTypeRestrictionsQuery userPlanBatchTypeRestrictionsQuery;

    public List<PlanBatchType> getAvailablePlanBatchTypes(@NotBlank String username) {
        return userPlanBatchTypeRestrictionsQuery.perform(username);
    }
}
