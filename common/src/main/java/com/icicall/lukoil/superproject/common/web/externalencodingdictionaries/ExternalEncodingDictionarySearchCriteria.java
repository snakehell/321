package com.icicall.lukoil.superproject.common.web.externalencodingdictionaries;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ExternalEncodingDictionarySearchCriteria {
    ExternalEncodingDictionaryBelonging belonging;
    String externalCode;
    ExternalEncodingDictionaryDocumentType documentType;
    String dictionaryCode;
}
