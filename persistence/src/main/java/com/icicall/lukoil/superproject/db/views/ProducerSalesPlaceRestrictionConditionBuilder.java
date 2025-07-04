package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.TableField;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS;
import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.applyUserBasedCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.checkRestrictionExists;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.select;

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

        Condition restriction = buildProducerSalesPlaceRestriction(isMatchedByProducer,
                isMatchedBySalesPlace,
                hasProducerRestrictions,
                hasSalesPlaceRestrictions);

        return applyUserBasedCondition(username, restriction);
    }

    private static Condition buildProducerSalesPlaceRestriction(@NonNull Condition isMatchedByProducer,
                                                                @NonNull Condition isMatchedBySalesPlace,
                                                                @NonNull Condition hasProducerRestrictions,
                                                                @NonNull Condition hasSalesPlaceRestrictions) {

        return hasProducerRestrictions.and(isMatchedByProducer)
                .or(hasSalesPlaceRestrictions.and(isMatchedBySalesPlace))
                .or(not(hasProducerRestrictions.or(hasSalesPlaceRestrictions)));
    }

    public static Condition buildProducerRestriction(String username,
                                                     @NonNull Field<UUID> producerId) {

        Condition isMatchedByProducer = exists(checkRestrictionExists(username,
                UserRestrictionType.PRODUCER,
                USER_RESTRICTION_ELEMENTS.VALUE.cast(UUID.class).eq(producerId)));

        Condition isMatchedBySalesPlace = buildRelatedCargoFlowCondition(username,
                producerId,
                CARGO_FLOWS.PRODUCER_ID,
                CARGO_FLOWS.SALES_PLACES_ID,
                UserRestrictionType.SALES_PLACE);

        Condition hasProducerRestrictions = exists(checkRestrictionExists(username, UserRestrictionType.PRODUCER));
        Condition hasSalesPlaceRestrictions = exists(checkRestrictionExists(username, UserRestrictionType.SALES_PLACE));

        Condition restriction = buildProducerSalesPlaceRestriction(isMatchedByProducer,
                isMatchedBySalesPlace,
                hasProducerRestrictions,
                hasSalesPlaceRestrictions);

        return applyUserBasedCondition(username, restriction);
    }

    public static Condition buildSalesPlaceRestriction(String username,
                                                       @NonNull Field<UUID> salesPlaceId) {

        Condition isMatchedByProducer = buildRelatedCargoFlowCondition(username,
                salesPlaceId,
                CARGO_FLOWS.SALES_PLACES_ID,
                CARGO_FLOWS.PRODUCER_ID,
                UserRestrictionType.PRODUCER);

        Condition isMatchedBySalesPlace = exists(checkRestrictionExists(username,
                UserRestrictionType.SALES_PLACE,
                USER_RESTRICTION_ELEMENTS.VALUE.cast(UUID.class).eq(salesPlaceId)));

        Condition hasProducerRestrictions = exists(checkRestrictionExists(username, UserRestrictionType.PRODUCER));
        Condition hasSalesPlaceRestrictions = exists(checkRestrictionExists(username, UserRestrictionType.SALES_PLACE));

        Condition restriction = buildProducerSalesPlaceRestriction(isMatchedByProducer,
                isMatchedBySalesPlace,
                hasProducerRestrictions,
                hasSalesPlaceRestrictions);

        return applyUserBasedCondition(username, restriction);
    }

    private static Condition buildRelatedCargoFlowCondition(String username,
                                                            @NonNull Field<UUID> fieldToCheck,
                                                            @NonNull TableField<?, UUID> selectField,
                                                            @NonNull TableField<?, UUID> joinField,
                                                            @NonNull UserRestrictionType restrictionType) {

        return fieldToCheck.in(select(selectField)
                .from(CARGO_FLOWS)
                .join(USER_RESTRICTION_ELEMENTS)
                    .on(USER_RESTRICTION_ELEMENTS.VALUE.cast(UUID.class).eq(joinField))
                .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username)
                        .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(restrictionType.name()))));
    }
}
