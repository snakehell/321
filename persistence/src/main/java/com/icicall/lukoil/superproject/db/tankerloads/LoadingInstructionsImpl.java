package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructions;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstruction;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingInstructionsImpl implements LoadingInstructions {

    Jooq jooq;
    EntityManager entityManager;

    @Override
    @Transactional
    public LoadingInstruction add(@NonNull LoadingInstruction loadingInstruction) {
        return entityManager.merge(loadingInstruction);
    }

    @Override
    public Integer getNextOrdinalNumberFor(@NonNull LocalDate creationDate) {
        var query = jooq.create().selectCount()
                .from(LOADING_INSTRUCTIONS)
                .where(LOADING_INSTRUCTIONS.CREATION_DATE.eq(creationDate))
                .fetchOne();
        return query.component1() + 1;
    }

    @Override
    public LoadingInstruction get(@NonNull UUID id) {
        return entityManager.find(LoadingInstruction.class, id);
    }
}
