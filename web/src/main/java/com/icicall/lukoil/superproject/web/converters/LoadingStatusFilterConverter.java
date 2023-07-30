package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import org.springframework.stereotype.Component;

@Component
public class LoadingStatusFilterConverter implements WorkplaceFilterConverter<LoadingStatus> {

    @Override
    public String convertToRaw(LoadingStatus status) {
        return status != null
                ? status.name()
                : null;
    }

    @Override
    public LoadingStatus convertToValue(String name) {
        return name != null
                ? LoadingStatus.valueOf(name)
                : null;
    }
}
