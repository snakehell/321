package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import org.springframework.stereotype.Component;

@Component
public class ExternalEncodingDictionaryBelongingConverter
        implements WorkplaceFilterConverter<ExternalEncodingDictionaryBelonging> {

    @Override
    public String convertToRaw(ExternalEncodingDictionaryBelonging type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public ExternalEncodingDictionaryBelonging convertToValue(String name) {
        return name != null
                ? ExternalEncodingDictionaryBelonging.valueOf(name)
                : null;
    }
}
