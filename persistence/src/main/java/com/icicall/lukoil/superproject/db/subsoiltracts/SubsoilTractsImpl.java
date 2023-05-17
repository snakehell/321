package com.icicall.lukoil.superproject.db.subsoiltracts;

import com.icicall.lukoil.superproject.application.subsoiltracts.SubsoilTracts;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.tables.SubsoilTracts.SUBSOIL_TRACTS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilTractsImpl implements SubsoilTracts {

    Jooq jooq;
    EntityManager em;

    @Override
    public Optional<SubsoilTract> findByCode(Integer code) {
        val query = jooq.create()
                .selectFrom(SUBSOIL_TRACTS)
                .where(SUBSOIL_TRACTS.CODE.eq(code));

        return jooq.fetchOptional(query, SubsoilTract.class);
    }

    @Override
    public SubsoilTract add(SubsoilTract subsoilTract) {
        return em.merge(subsoilTract);
    }
}
