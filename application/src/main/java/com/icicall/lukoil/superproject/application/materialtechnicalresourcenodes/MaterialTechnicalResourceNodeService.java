package com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes;

import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceNodeService {
    MaterialTechnicalResourceNodesGetQuery materialTechnicalResourceNodesGetQuery;
    MaterialTechnicalResources materialTechnicalResources;
    MaterialTechnicalResourceNodeMapper mapper;

    public List<MaterialTechnicalResourceNodeDto> getAll(
            @NonNull MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        return materialTechnicalResourceNodesGetQuery.perform(searchCriteria);
    }

    public List<MaterialTechnicalResourceNodeDto> getAvailableForPlanning(String userName) {
        return materialTechnicalResources.getAvailableForPlanning(userName);
    }

    public MaterialTechnicalResourceNodeDto get(UUID id) {
        return mapper.mapToDto(materialTechnicalResources.get(id));
    }

    public Optional<MaterialTechnicalResourceNodeDto> findByCode(String code) {
        return materialTechnicalResources.findByCode(code)
                .map(mapper::mapToDto);
    }

    public MaterialTechnicalResourceNodeDto getByCode(String code) {
        return findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("No entity found with code " + code));
    }
}
