package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructionDocumentTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionDocumentType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_DOCUMENT_TYPES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingInstructionDocumentTypesImpl implements LoadingInstructionDocumentTypes {

    Jooq jooq;

    @Override
    public List<LoadingInstructionDocumentType> getAll(Boolean binding) {
        var query = jooq.create()
                .select()
                .from(LOADING_INSTRUCTION_DOCUMENT_TYPES)
                .where(buildCondition(binding));
        return jooq.fetch(query, LoadingInstructionDocumentType.class);
    }

    private Condition buildCondition(Boolean binding) {
        Condition condition = noCondition();
        if (binding != null) {
            condition = condition.and(LOADING_INSTRUCTION_DOCUMENT_TYPES.BINDING.eq(binding));
        }
        return condition;
    }
}
