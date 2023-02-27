package com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceClassService {
    MaterialTechnicalResourceClasses resourceClasses;

    public Optional<MaterialTechnicalResourceClass> findByCode(String code) {
        return resourceClasses.findByCode(code);
    }

    @Transactional
    public MaterialTechnicalResourceClass save(MaterialTechnicalResourceClass materialTechnicalResourceClass) {
        return resourceClasses.add(materialTechnicalResourceClass);
    }
}
