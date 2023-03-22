package com.icicall.lukoil.superproject.application.externalencodingdictionaries;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.domain.main.externalencodingdictionaries.ExternalEncodingDictionary;
import lombok.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface ExternalEncodingDictionaries {

    Collection<ExternalEncodingDictionary> getAll(@NonNull ExternalEncodingDictionarySearchCriteria searchCriteria);

    ExternalEncodingDictionary get(@NonNull UUID id);

    ExternalEncodingDictionary add(ExternalEncodingDictionary externalEncodingDictionary);

    void remove(@NonNull UUID id);
}
