package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import org.springframework.stereotype.Component;

@Component
public class PlanBatchTypeFilterConverter implements WorkplaceFilterConverter<PlanBatchType> {

    @Override
    public String convertToRaw(PlanBatchType type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public PlanBatchType convertToValue(String name) {
        return name != null
                ? PlanBatchType.valueOf(name)
                : null;
    }
}
