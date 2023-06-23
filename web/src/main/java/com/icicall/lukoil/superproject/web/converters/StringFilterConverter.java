package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import org.springframework.stereotype.Component;

@Component
public class StringFilterConverter implements WorkplaceFilterConverter<String> {
    @Override
    public String convertToRaw(String value) {
        return value;
    }

    @Override
    public String convertToValue(String raw) {
        return raw;
    }
}
