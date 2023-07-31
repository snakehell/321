package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import org.springframework.stereotype.Component;

@Component
public class ExternalEncodingDictionaryDocumentTypeConverter
        implements WorkplaceFilterConverter<ExternalEncodingDictionaryDocumentType> {

    @Override
    public String convertToRaw(ExternalEncodingDictionaryDocumentType type) {
        return type != null
                ? type.name()
                : null;
    }

    @Override
    public ExternalEncodingDictionaryDocumentType convertToValue(String name) {
        return name != null
                ? ExternalEncodingDictionaryDocumentType.valueOf(name)
                : null;
    }
}
