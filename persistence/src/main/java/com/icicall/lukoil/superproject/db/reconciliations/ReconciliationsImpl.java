package com.icicall.lukoil.superproject.db.reconciliations;

import com.icicall.lukoil.superproject.application.reconciliations.Reconciliations;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.reconciliations.Reconciliation;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.time.LocalDate;

import static com.icicall.lukoil.superproject.db.Tables.RECONCILIATIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReconciliationsImpl implements Reconciliations {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public boolean isExistsOnDate(@NonNull LocalDate date) {
        val query = jooq.create()
                .selectFrom(RECONCILIATIONS)
                .where(RECONCILIATIONS.DATE.eq(date));
        return jooq.create().fetchExists(query);
    }

    @Override
    @Transactional
    public Reconciliation add(@NonNull Reconciliation reconciliation) {
        return entityManager.merge(reconciliation);
    }
}
