package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class IntegerFilterConverter implements WorkplaceFilterConverter<Integer> {

    @Override
    public String convertToRaw(Integer value) {
        return value != null
                ? value.toString()
                : null;
    }

    @Override
    public Integer convertToValue(String raw) {
        return StringUtils.hasText(raw)
                ? Integer.parseInt(raw)
                : null;
    }
}
