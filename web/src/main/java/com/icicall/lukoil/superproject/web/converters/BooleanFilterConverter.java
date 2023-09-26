package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class BooleanFilterConverter implements WorkplaceFilterConverter<Boolean> {
    @Override
    public String convertToRaw(Boolean value) {
        return value != null
                ? value.toString()
                : null;
    }

    @Override
    public Boolean convertToValue(String raw) {
        return StringUtils.isBlank(raw)
                ? null
                : Boolean.getBoolean(raw);
    }
}
