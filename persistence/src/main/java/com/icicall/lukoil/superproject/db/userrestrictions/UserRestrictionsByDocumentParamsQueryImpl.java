package com.icicall.lukoil.superproject.db.userrestrictions;

import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsByDocumentParamsQuery;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsDocumentParams;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTIONS;
import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.PRODUCER;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.SALES_PLACE;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRestrictionsByDocumentParamsQueryImpl implements UserRestrictionsByDocumentParamsQuery {

    Jooq jooq;

    @Override
    public List<String> perform(Set<UserRestrictionsDocumentParams> params, Collection<String> usernames) {
        val query = jooq.create()
                .select(USER_RESTRICTIONS.USERNAME)
                .from(USER_RESTRICTIONS)
                .where(USER_RESTRICTIONS.USERNAME.in(usernames)
                        .and(buildCondition(params)));

        return query.fetch(r -> r.get(USER_RESTRICTIONS.USERNAME));
    }

    private Condition buildCondition(Set<UserRestrictionsDocumentParams> params) {
        Condition condition = noCondition();
        int counter = 0;

        for (val param : params) {
            condition = counter < 1
                    ? buildParamsCondition(param)
                    : condition.or(buildParamsCondition(param));
            counter++;
        }

        return condition;
    }

    private Condition buildParamsCondition(UserRestrictionsDocumentParams param) {
        Condition cargoTypeRestriction = buildUserCargoTypeRestrictions(param.getCargoType());

        if (param.getProducerId() != null && param.getSalesPlaceId() != null) {
            return ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction(
                            USER_RESTRICTIONS.USERNAME,
                            cast(param.getProducerId(), UUID.class),
                            cast(param.getSalesPlaceId(), UUID.class))
                    .and(cargoTypeRestriction);
        }

        if (param.getProducerId() != null) {
            return buildUserRestrictionsCondition(PRODUCER, param.getProducerId())
                    .and(cargoTypeRestriction);
        }

        if (param.getSalesPlaceId() != null) {
            return buildUserRestrictionsCondition(SALES_PLACE, param.getSalesPlaceId())
                    .and(cargoTypeRestriction);
        }

        return cargoTypeRestriction;
    }

    private Condition buildUserRestrictionsCondition(UserRestrictionType type, UUID id) {
        return buildUserRestrictionCondition(
                USER_RESTRICTIONS.USERNAME, cast(id, UUID.class), UUID.class, type);
    }

    private Condition buildUserCargoTypeRestrictions(CargoType cargoType) {
        return exists(selectOne()
                .from(USER_RESTRICTION_ELEMENTS)
                .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(USER_RESTRICTIONS.USERNAME))
                .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.CARGO_TYPE.name()))
                .and(USER_RESTRICTION_ELEMENTS.VALUE.eq(cargoType.name())));
    }
}
