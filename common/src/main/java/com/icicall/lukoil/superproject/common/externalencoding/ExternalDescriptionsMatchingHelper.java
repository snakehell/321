package com.icicall.lukoil.superproject.common.externalencoding;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import lombok.AllArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@AllArgsConstructor
public class ExternalDescriptionsMatchingHelper {
    private Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches =
            new HashMap<>();

    public <T> Optional<String> getDescription(T object,
                                               Function<T, String> codeExtractor,
                                               ExternalEncodingDictionaryDocumentType type) {
        return Optional.ofNullable(codeExtractor.apply(object))
                .map(code -> getDescription(code, type));
    }

    private String getDescription(String code, ExternalEncodingDictionaryDocumentType type) {

        if (!matches.containsKey(type) || !matches.get(type).containsKey(code)) {
            return null;
        }

        if (matches.get(type).get(code).size() == 1) {
            return matches.get(type).get(code).get(0).getDescription();
        }

        return null;
    }
}
