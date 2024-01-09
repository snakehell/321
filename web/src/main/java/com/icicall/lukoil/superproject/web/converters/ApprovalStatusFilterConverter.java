package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import org.springframework.stereotype.Component;

@Component
public class ApprovalStatusFilterConverter implements WorkplaceFilterConverter<ApprovalStatus> {

    @Override
    public String convertToRaw(ApprovalStatus status) {
        return status != null
                ? status.name()
                : null;
    }

    @Override
    public ApprovalStatus convertToValue(String name) {
        return name != null
                ? ApprovalStatus.valueOf(name)
                : null;
    }
}
