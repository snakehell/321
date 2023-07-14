package com.icicall.lukoil.superproject.db.salesplaces;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaces;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.tables.SalesPlaces.SALES_PLACES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlacesImpl implements SalesPlaces {

    Jooq jooq;
    EntityManager em;

    @Override
    public Optional<SalesPlace> findByCode(String code) {
        var query = jooq.create()
                .selectFrom(SALES_PLACES)
                .where(SALES_PLACES.CODE.eq(code));

        return jooq.fetchOptional(query, SalesPlace.class);
    }

    @Override
    @Transactional
    public SalesPlace save(SalesPlace entity) {
        return em.merge(entity);
    }
}
