package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructionDocumentTypes;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionDocumentType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_DOCUMENT_TYPES;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingInstructionDocumentTypesImpl implements LoadingInstructionDocumentTypes {

    Jooq jooq;

    EntityManager entityManager;

    @Override
    public List<LoadingInstructionDocumentType> getAll() {
        var query = jooq.create()
                .selectFrom(LOADING_INSTRUCTION_DOCUMENT_TYPES);
        return jooq.fetch(query, LoadingInstructionDocumentType.class);
    }

    @Override
    public List<LoadingInstructionDocumentTypeDto> getReports(
            LoadingInstructionDocumentTypeSearchCriteria searchCriteria) {
        Field<Boolean> used = field(exists(selectOne()
                .from(LOADING_INSTRUCTION_DOCUMENTS)
                .where(LOADING_INSTRUCTION_DOCUMENTS.LOADING_INSTRUCTION_DOCUMENT_TYPE_ID
                        .eq(LOADING_INSTRUCTION_DOCUMENT_TYPES.ID))));

        var query = jooq.create()
                .select(LOADING_INSTRUCTION_DOCUMENT_TYPES.ID,
                        LOADING_INSTRUCTION_DOCUMENT_TYPES.NAME,
                        LOADING_INSTRUCTION_DOCUMENT_TYPES.DEFAULT_ORDINAL_NUMBER,
                        LOADING_INSTRUCTION_DOCUMENT_TYPES.DEFAULT_COPIES_NUMBER,
                        LOADING_INSTRUCTION_DOCUMENT_TYPES.DEFAULT_ORIGINALS_NUMBER,
                        LOADING_INSTRUCTION_DOCUMENT_TYPES.BINDING,
                        LOADING_INSTRUCTION_DOCUMENT_TYPES.ACTIVITY,
                        used)
                .from(LOADING_INSTRUCTION_DOCUMENT_TYPES)
                .where(buildSearchCondition(searchCriteria))
                .orderBy(LOADING_INSTRUCTION_DOCUMENT_TYPES.ACTIVITY.desc(),
                        LOADING_INSTRUCTION_DOCUMENT_TYPES.DEFAULT_ORDINAL_NUMBER,
                        LOADING_INSTRUCTION_DOCUMENT_TYPES.BINDING.desc());

        return query.fetch(r -> LoadingInstructionDocumentTypeDto.builder()
                .id(r.get(LOADING_INSTRUCTION_DOCUMENT_TYPES.ID))
                .name(r.get(LOADING_INSTRUCTION_DOCUMENT_TYPES.NAME))
                .defaultOrdinalNumber(r.get(LOADING_INSTRUCTION_DOCUMENT_TYPES.DEFAULT_ORDINAL_NUMBER))
                .defaultCopiesNumber(r.get(LOADING_INSTRUCTION_DOCUMENT_TYPES.DEFAULT_COPIES_NUMBER))
                .defaultOriginalsNumber(r.get(LOADING_INSTRUCTION_DOCUMENT_TYPES.DEFAULT_ORIGINALS_NUMBER))
                .binding(r.get(LOADING_INSTRUCTION_DOCUMENT_TYPES.BINDING))
                .activity(r.get(LOADING_INSTRUCTION_DOCUMENT_TYPES.ACTIVITY))
                .used(r.get(used))
                .build());
    }

    @Override
    public LoadingInstructionDocumentType get(UUID id) {
        return entityManager.find(LoadingInstructionDocumentType.class, id);
    }

    @Override
    public boolean nameAlreadyUsed(LoadingInstructionDocumentTypeDto dto) {
        return jooq.create()
                .fetchExists(
                    jooq.create()
                        .selectOne()
                        .from(LOADING_INSTRUCTION_DOCUMENT_TYPES)
                        .where(LOADING_INSTRUCTION_DOCUMENT_TYPES.ID.notEqual(dto.getId()))
                            .and(LOADING_INSTRUCTION_DOCUMENT_TYPES.NAME.eq(dto.getName()))
                );
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        LoadingInstructionDocumentType loadingInstructionDocumentType = entityManager.find(
                LoadingInstructionDocumentType.class, id);
        entityManager.remove(loadingInstructionDocumentType);
    }

    @Override
    @Transactional
    public LoadingInstructionDocumentType add(LoadingInstructionDocumentType type) {
        return entityManager.merge(type);
    }

    private Condition buildSearchCondition(LoadingInstructionDocumentTypeSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(LOADING_INSTRUCTION_DOCUMENT_TYPES.NAME.likeIgnoreCase(pattern));
        }

        return condition;
    }
}
