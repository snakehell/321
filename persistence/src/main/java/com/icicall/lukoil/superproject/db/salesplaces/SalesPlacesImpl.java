package com.icicall.lukoil.superproject.db.salesplaces;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaces;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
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

import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTRIES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectDistinct;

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
                .from(SALES_PLACES)
                .leftJoin(COUNTRIES).on(COUNTRIES.ID.eq(SALES_PLACES.COUNTRY_ID))
                .where(buildCondition(searchCriteria))
                .orderBy(SALES_PLACES.NAME);
        return jooq.fetch(query, SalesPlace.class);
    }

    private Condition buildCondition(SalesPlaceSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getUsername()) && searchCriteria.isRestricted()) {
            val salesPlaceRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    SALES_PLACES.ID,
                    UUID.class,
                    UserRestrictionType.SALES_PLACE);

            condition = condition.and(salesPlaceRestriction);
        }

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(SALES_PLACES.NAME.likeIgnoreCase(template)
                    .or(SALES_PLACES.FULL_NAME.likeIgnoreCase(template))
                    .or(SALES_PLACES.ENGLISH_NAME.likeIgnoreCase(template))
                    .or(SALES_PLACES.EXTERNAL_CODE.likeIgnoreCase(template)));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(SALES_PLACES.CODE.eq(searchCriteria.getCode()));
        }

        if (searchCriteria.getCountry() != null) {
            condition = condition.and(SALES_PLACES.COUNTRY_ID.eq(searchCriteria.getCountry().getId()));
        }

        if (searchCriteria.getActive() != null) {
            condition = condition.and(SALES_PLACES.ACTIVE.eq(searchCriteria.getActive()));
        }

        if (StringUtils.hasText(searchCriteria.getCountryNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getCountryNameTemplate());

            condition = condition.and(COUNTRIES.NAME.likeIgnoreCase(pattern)
                    .or(COUNTRIES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(SALES_PLACES.ID.in(
                    selectDistinct(CARGO_FLOWS.SALES_PLACES_ID)
                            .from(CARGO_FLOWS)
                            .where(CARGO_FLOWS.ACTIVE.isTrue())));
        }

        return condition;
    }
}
