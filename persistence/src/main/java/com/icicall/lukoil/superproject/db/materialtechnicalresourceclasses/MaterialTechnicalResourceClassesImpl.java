package com.icicall.lukoil.superproject.db.materialtechnicalresourceclasses;

import com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses.MaterialTechnicalResourceClasses;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCE_CLASSES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceClassesImpl implements MaterialTechnicalResourceClasses {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public MaterialTechnicalResourceClass get(@NonNull UUID id) {
        return entityManager.find(MaterialTechnicalResourceClass.class, id);
    }

    @Override
    public Optional<MaterialTechnicalResourceClass> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                .where(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.eq(code));

        return jooq.fetchOptional(query, MaterialTechnicalResourceClass.class);
    }

    @Override
    @Transactional
    public MaterialTechnicalResourceClass add(MaterialTechnicalResourceClass materialTechnicalResourceClass) {
        return entityManager.merge(materialTechnicalResourceClass);
    }
}
