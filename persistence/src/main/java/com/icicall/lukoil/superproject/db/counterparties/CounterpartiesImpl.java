package com.icicall.lukoil.superproject.db.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.Counterparties;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartiesImpl implements Counterparties {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<Counterparty> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(COUNTERPARTIES)
                .where(COUNTERPARTIES.CODE.eq(code));

        return jooq.fetchOptional(query, Counterparty.class);
    }

    @Override
    @Transactional
    public Counterparty add(Counterparty counterparty) {
        return entityManager.merge(counterparty);
    }
}
