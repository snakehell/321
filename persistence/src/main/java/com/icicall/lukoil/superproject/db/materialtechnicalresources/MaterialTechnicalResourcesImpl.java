package com.icicall.lukoil.superproject.db.materialtechnicalresources;

import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.lang3.StringUtils;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_ENCODING_DICTIONARIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static org.jooq.impl.DSL.noCondition;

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
    public Optional<MaterialTechnicalResource> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        val query = jooq.create()
                .select(MATERIAL_TECHNICAL_RESOURCES.asterisk())
                .from(MATERIAL_TECHNICAL_RESOURCES)
                .join(EXTERNAL_ENCODING_DICTIONARIES)
                .on(EXTERNAL_ENCODING_DICTIONARIES.DICTIONARY_CODE.eq(MATERIAL_TECHNICAL_RESOURCES.CODE))
                .and(EXTERNAL_ENCODING_DICTIONARIES.DOCUMENT_TYPE
                        .eq(ExternalEncodingDictionaryDocumentType.PRODUCT.name()))
                .where(EXTERNAL_ENCODING_DICTIONARIES.EXTERNAL_CODE.eq(code))
                .and(EXTERNAL_ENCODING_DICTIONARIES.BELONGING.eq(externalEncodingDictionaryBelonging.name()));

        return jooq.fetchOptional(query, MaterialTechnicalResource.class);
    }

    @Override
    @Transactional
    public MaterialTechnicalResource add(MaterialTechnicalResource materialTechnicalResource) {
        return entityManager.merge(materialTechnicalResource);
    }

    @Override
    public List<MaterialTechnicalResource> getServices(MaterialTechnicalResourceSearchCriteria searchCriteria) {
        var query = jooq.create()
                .selectFrom(MATERIAL_TECHNICAL_RESOURCES)
                .where(buildServicesCondition(searchCriteria));

        return jooq.fetch(query, MaterialTechnicalResource.class);
    }

    private Condition buildServicesCondition(MaterialTechnicalResourceSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.isNotBlank(searchCriteria.getNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());

            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.NAME.likeIgnoreCase(pattern))
                    .or(MATERIAL_TECHNICAL_RESOURCES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME.likeIgnoreCase(pattern));
        }

        condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.like("9%"));

        return condition;
    }
}
