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
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.selectOne;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProducerSalesPlaceRestrictionConditionBuilder {

    public static Condition buildProducerSalesPlaceRestriction(String username,
                                                               @NonNull Field<UUID> producerId,
                                                               @NonNull Field<UUID> salesPlaceID) {
        return applyUserBasedCondition(username,
                () -> buildProducerSalesPlaceRestriction(cast(username, String.class), producerId, salesPlaceID));
    }

    public static Condition buildProducerSalesPlaceRestriction(@NonNull Field<String> username,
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

        return buildProducerSalesPlaceRestriction(isMatchedByProducer,
                isMatchedBySalesPlace,
                hasProducerRestrictions,
                hasSalesPlaceRestrictions);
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
                CARGO_FLOWS.SALES_PLACES_ID,
                UserRestrictionType.SALES_PLACE,
                CARGO_FLOWS.PRODUCER_ID.eq(producerId));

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
                CARGO_FLOWS.PRODUCER_ID,
                UserRestrictionType.PRODUCER,
                CARGO_FLOWS.SALES_PLACES_ID.eq(salesPlaceId));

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
                                                            @NonNull TableField<?, UUID> restrictionJoinField,
                                                            @NonNull UserRestrictionType restrictionType,
                                                            @NonNull Condition matchingCondition) {

        return exists(selectOne()
                .from(CARGO_FLOWS)
                .join(USER_RESTRICTION_ELEMENTS)
                    .on(USER_RESTRICTION_ELEMENTS.VALUE.cast(UUID.class).eq(restrictionJoinField))
                .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username)
                        .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(restrictionType.name()))
                        .and(matchingCondition)));
    }
}
