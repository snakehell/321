package com.icicall.lukoil.superproject.application.materialtechnicalresources;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MaterialTechnicalResources {

    MaterialTechnicalResource get(@NonNull UUID id);

    List<MaterialTechnicalResourceNodeDto> getAvailableForPlanning(String username);

    Optional<MaterialTechnicalResource> findByCode(String code);

    Optional<MaterialTechnicalResource> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging);

    MaterialTechnicalResource add(MaterialTechnicalResource materialTechnicalResource);

    List<MaterialTechnicalResource> getServices(MaterialTechnicalResourceSearchCriteria searchCriteria);
}
