package com.icicall.lukoil.superproject.common.externalencoding;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public class ExternalDescriptionsMatchingHelper {
    private final Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches;

    public ExternalDescriptionsMatchingHelper(
            Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches) {
        this.matches = Objects.requireNonNullElseGet(matches, Map::of);
    }

    public <T> Optional<String> getDescription(T object,
                                               Function<T, String> codeExtractor,
                                               ExternalEncodingDictionaryDocumentType type) {

        return Optional.ofNullable(object)
                .map(codeExtractor)
                .map(code -> getDescription(code, type));
    }

    private String getDescription(String code, ExternalEncodingDictionaryDocumentType type) {
        List<ExternalEncodingDictionaryDto> externalEncodingDictionaries = matches.getOrDefault(type, Map.of())
                .getOrDefault(code, List.of());

        if (externalEncodingDictionaries.size() == 1) {
            return externalEncodingDictionaries.get(0).getDescription();
        }

        return null;
    }

    public <T> void handleMappingConflicts(Collection<T> elements,
                                           Function<T, String> codeExtractor,
                                           Function<T, String> nameExtractor,
                                           ExternalEncodingDictionaryDocumentType type,
                                           Consumer<List<String>> noMatchesMessageHandler,
                                           Consumer<List<String>> multipleMatchesMessageHandler) {

        Map<String, List<ExternalEncodingDictionaryDto>> descriptions = matches.get(type);
        List<String> noMatches = new ArrayList<>();
        List<String> multipleMatches = new ArrayList<>();

        elements.forEach(el -> {
            String code = codeExtractor.apply(el);
            String name = nameExtractor.apply(el);
            List<ExternalEncodingDictionaryDto> description = descriptions.get(code);

            if (description == null || description.isEmpty()) {
                noMatches.add(name);
            } else if (description.size() > 1) {
                multipleMatches.add(name);
            }
        });

        noMatchesMessageHandler.accept(noMatches);
        multipleMatchesMessageHandler.accept(multipleMatches);
    }
}
