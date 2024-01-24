package com.icicall.lukoil.superproject.common.web.externalencodingdictionaries;

import lombok.Builder;
import lombok.Value;

import java.util.Collection;

@Value
@Builder
public class ExternalEncodingDictionarySearchCriteria {
    ExternalEncodingDictionaryBelonging belonging;
    String externalCode;
    ExternalEncodingDictionaryDocumentType documentType;
    Collection<String> dictionaryCodes;
}
