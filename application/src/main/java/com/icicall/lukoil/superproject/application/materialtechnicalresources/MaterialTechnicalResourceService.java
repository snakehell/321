package com.icicall.lukoil.superproject.application.materialtechnicalresources;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceService {
    MaterialTechnicalResources resources;
    MaterialTechnicalResourceMapper mapper;

    public MaterialTechnicalResourceDto get(@NonNull UUID id) {
        return mapper.mapToDto(resources.get(id));
    }

    public Optional<MaterialTechnicalResource> findByCode(String code) {
        return resources.findByCode(code);
    }

    public Optional<MaterialTechnicalResource> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        return resources.findByCode(code, externalEncodingDictionaryBelonging);
    }

    @Transactional
    public MaterialTechnicalResource save(MaterialTechnicalResource materialTechnicalResource) {
        return resources.add(materialTechnicalResource);
    }

    @Transactional
    public MaterialTechnicalResource save(MaterialTechnicalResourceDto dto) {
        return resources.add(mapper.mapToEntity(dto));
    }

    public List<MaterialTechnicalResourceDto> getServices(MaterialTechnicalResourceSearchCriteria searchCriteria) {
        return resources.getServices(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }
}
