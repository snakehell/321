package com.icicall.lukoil.superproject.db.materialtechnicalresources;

import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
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

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourcesImpl implements MaterialTechnicalResources {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public MaterialTechnicalResource get(@NonNull UUID id) {
        return entityManager.find(MaterialTechnicalResource.class, id);
    }

    @Override
    public Optional<MaterialTechnicalResource> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(MATERIAL_TECHNICAL_RESOURCES)
                .where(MATERIAL_TECHNICAL_RESOURCES.CODE.eq(code));

        return jooq.fetchOptional(query, MaterialTechnicalResource.class);
    }

    @Override
    @Transactional
    public MaterialTechnicalResource add(MaterialTechnicalResource materialTechnicalResource) {
        return entityManager.merge(materialTechnicalResource);
    }
}
