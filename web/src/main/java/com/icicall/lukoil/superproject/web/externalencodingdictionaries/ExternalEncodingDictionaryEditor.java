package com.icicall.lukoil.superproject.web.externalencodingdictionaries;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExternalEncodingDictionaryEditor implements EditorController<ExternalEncodingDictionaryDto> {

    @Getter
    ExternalEncodingDictionaryDto externalEncodingDictionary;

    final ExternalEncodingDictionaryService service;

    @Override
    public void prepare(ExternalEncodingDictionaryDto externalEncodingDictionary) {
        this.externalEncodingDictionary = externalEncodingDictionary;
    }

    @Override
    public void save() {
        service.save(externalEncodingDictionary);
    }
}
