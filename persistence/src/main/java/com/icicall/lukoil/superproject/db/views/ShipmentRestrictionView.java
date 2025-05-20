package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Record;
import org.jooq.Select;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.selectFrom;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ShipmentRestrictionView {

    public static Select<? extends Record> buildShipmentRestriction(String username) {
        return selectFrom(SHIPMENT_CONDITIONS)
                .where(buildUserRestrictionCondition(username,
                        SHIPMENT_CONDITIONS.ID,
                        UUID.class,
                        UserRestrictionType.SHIPMENT_CONDITION));
    }
}
