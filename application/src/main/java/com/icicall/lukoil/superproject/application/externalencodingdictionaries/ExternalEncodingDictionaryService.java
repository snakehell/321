package com.icicall.lukoil.superproject.application.externalencodingdictionaries;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.domain.main.externalencodingdictionaries.ExternalEncodingDictionary;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalEncodingDictionaryService {

    final ExternalEncodingDictionaries externalEncodingDictionaries;
    final ExternalEncodingDictionaryMapper mapper;

    public List<ExternalEncodingDictionaryDto> getAll(
            @NonNull ExternalEncodingDictionarySearchCriteria searchCriteria) {
        return externalEncodingDictionaries.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public Map<String, List<ExternalEncodingDictionaryDto>> getGroupedByDictionaryCodes(
            @NonNull ExternalEncodingDictionarySearchCriteria searchCriteria) {

        return externalEncodingDictionaries.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.groupingBy(ExternalEncodingDictionaryDto::getDictionaryCode, toList()));
    }

    public ExternalEncodingDictionaryDto get(UUID id) {
        return mapper.mapToDto(externalEncodingDictionaries.get(id));
    }

    @Transactional
    public ExternalEncodingDictionary save(ExternalEncodingDictionaryDto dto) {
        ExternalEncodingDictionary externalEncodingDictionary = mapper.mapToEntity(dto);
        return externalEncodingDictionaries.add(externalEncodingDictionary);
    }

    @Transactional
    public void remove(UUID id) {
        externalEncodingDictionaries.remove(id);
    }

    public Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>>
            buildExternalDescriptions(Map<ExternalEncodingDictionaryDocumentType, Set<String>> codesByType,
                                      ExternalEncodingDictionaryBelonging belonging) {

        return codesByType.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> getDescriptions(entry.getKey(), entry.getValue(), belonging)));
    }

    private Map<String, List<ExternalEncodingDictionaryDto>> getDescriptions(
            ExternalEncodingDictionaryDocumentType type,
            Set<String> codes,
            ExternalEncodingDictionaryBelonging belonging) {

        if (CollectionUtils.isEmpty(codes)) {
            return Collections.emptyMap();
        }

        ExternalEncodingDictionarySearchCriteria searchCriteria = ExternalEncodingDictionarySearchCriteria.builder()
                .documentType(type)
                .dictionaryCodes(codes)
                .belonging(belonging)
                .build();

        return getGroupedByDictionaryCodes(searchCriteria);
    }
}
