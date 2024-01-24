package com.icicall.lukoil.superproject.common.externalencoding;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import lombok.AllArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
public class ExternalDescriptionsMatchingHelper {
    private Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches =
            new HashMap<>();

    public String getDescription(String code, ExternalEncodingDictionaryDocumentType type) {

        if (!matches.containsKey(type) || !matches.get(type).containsKey(code)) {
            return null;
        }

        if (matches.get(type).get(code).size() == 1) {
            return matches.get(type).get(code).get(0).getDescription();
        }

        return null;
    }
}
