package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructionDocumentTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionDocumentType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_DOCUMENT_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingInstructionDocumentTypesImpl implements LoadingInstructionDocumentTypes {

    Jooq jooq;

    @Override
    public List<LoadingInstructionDocumentType> getAll() {
        var query = jooq.create()
                .selectFrom(LOADING_INSTRUCTION_DOCUMENT_TYPES);
        return jooq.fetch(query, LoadingInstructionDocumentType.class);
    }
}
