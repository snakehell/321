package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.applyUserBasedCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.checkRestrictionExists;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.not;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProducerSalesPlaceRestrictionConditionBuilder {

    public static Condition buildProducerSalesPlaceRestriction(String username,
                                                               @NonNull Field<UUID> producerId,
                                                               @NonNull Field<UUID> salesPlaceID) {

        Condition isMatchedByProducer = exists(checkRestrictionExists(username,
                UserRestrictionType.PRODUCER,
                USER_RESTRICTION_ELEMENTS.VALUE.cast(UUID.class).eq(producerId)));

        Condition isMatchedBySalesPlace = exists(checkRestrictionExists(username,
                UserRestrictionType.SALES_PLACE,
                USER_RESTRICTION_ELEMENTS.VALUE.cast(UUID.class).eq(salesPlaceID)));

        Condition hasProducerRestrictions = exists(checkRestrictionExists(username, UserRestrictionType.PRODUCER));
        Condition hasSalesPlaceRestrictions = exists(checkRestrictionExists(username, UserRestrictionType.SALES_PLACE));

        Condition producerSalesPlaceRestriction = hasProducerRestrictions.and(isMatchedByProducer)
                .or(hasSalesPlaceRestrictions.and(isMatchedBySalesPlace))
                .or(not(hasProducerRestrictions.or(hasSalesPlaceRestrictions)));

        return applyUserBasedCondition(username, producerSalesPlaceRestriction);
    }
}
