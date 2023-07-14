package com.icicall.lukoil.superproject.db.salesplaces;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaces;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.Tables;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.SalesPlaces.SALES_PLACES;
import static org.jooq.impl.DSL.noCondition;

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

    @Override
    public SalesPlace get(UUID id) {
        return em.find(SalesPlace.class, id);
    }

    @Override
    public Collection<SalesPlace> getAll(@NonNull SalesPlaceSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(Tables.SALES_PLACES)
                .where(buildCondition(searchCriteria))
                .orderBy(Tables.SALES_PLACES.NAME);
        return jooq.fetch(query, SalesPlace.class);
    }

    private Condition buildCondition(SalesPlaceSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(Tables.SALES_PLACES.NAME.likeIgnoreCase(template)
                    .or(Tables.SALES_PLACES.FULL_NAME.likeIgnoreCase(template))
                    .or(Tables.SALES_PLACES.ENGLISH_NAME.likeIgnoreCase(template))
                    .or(Tables.SALES_PLACES.EXTERNAL_CODE.likeIgnoreCase(template)));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(Tables.SALES_PLACES.CODE.eq(searchCriteria.getCode()));
        }

        if (searchCriteria.getCountry() != null) {
            condition = condition.and(Tables.SALES_PLACES.COUNTRY_ID
                    .eq(searchCriteria.getCountry().getId()));
        }

        if (searchCriteria.getActive() != null) {
            condition = condition.and(Tables.SALES_PLACES.ACTIVE
                    .eq(searchCriteria.getActive()));
        }

        return condition;
    }


}
