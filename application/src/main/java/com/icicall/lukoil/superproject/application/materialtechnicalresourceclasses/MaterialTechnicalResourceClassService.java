package com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses;

import com.icicall.lukoil.superproject.common.web.materialtechnicalresourceclasses.MaterialTechnicalResourceClassDto;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceClassService {
    MaterialTechnicalResourceClasses resourceClasses;
    MaterialTechnicalResourceClassMapper mapper;

    public MaterialTechnicalResourceClassDto get(@NonNull UUID id) {
        return mapper.mapToDto(resourceClasses.get(id));
    }

    public Optional<MaterialTechnicalResourceClass> findByCode(String code) {
        return resourceClasses.findByCode(code);
    }

    @Transactional
    public MaterialTechnicalResourceClass save(MaterialTechnicalResourceClass materialTechnicalResourceClass) {
        return resourceClasses.add(materialTechnicalResourceClass);
    }
}
