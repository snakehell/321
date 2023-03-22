package com.icicall.lukoil.superproject.web.externalencodingdictionaries;

import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExternalEncodingDictionaryManager {

    final ExternalEncodingDictionaryService externalEncodingDictionaryService;

    @Getter
    final Filters filters;

    @Getter
    List<ExternalEncodingDictionaryDto> items;

    @PostConstruct
    public void update() {
        items = externalEncodingDictionaryService.getAll(filters.toSearchCriteria());
    }

    public ExternalEncodingDictionaryDto create() {
        return ExternalEncodingDictionaryDto.builder()
                .build();
    }

    public ExternalEncodingDictionaryDto get(UUID id) {
        return externalEncodingDictionaryService.get(id);
    }

    public void remove(ExternalEncodingDictionaryDto dto) {
        items.remove(dto);
        externalEncodingDictionaryService.remove(dto.getId());
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        ExternalEncodingDictionaryBelonging belonging;
        String externalCode;
        ExternalEncodingDictionaryDocumentType documentType;
        String dictionaryCode;

        public ExternalEncodingDictionarySearchCriteria toSearchCriteria() {
            return ExternalEncodingDictionarySearchCriteria.builder()
                    .belonging(belonging)
                    .externalCode(externalCode)
                    .documentType(documentType)
                    .dictionaryCode(dictionaryCode)
                    .build();
        }
    }
}
