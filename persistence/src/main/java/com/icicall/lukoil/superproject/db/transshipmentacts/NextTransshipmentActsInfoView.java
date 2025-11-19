package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.db.tables.TransshipmentActPositions;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActTypes;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.COMMISSION_ACCEPTANCE;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

public class NextTransshipmentActsInfoView {

    public static Select<? extends Record> buildNextActsInfo() {
        return buildNextActsInfo(null);
    }

    public static Select<? extends Record> buildNextActsInfo(Field<UUID> positionShipmentId) {
        return buildNextActsInfo(positionShipmentId, null);
    }

    public static Select<? extends Record> buildNextActsInfo(Field<UUID> positionShipmentId,
                                                             Field<UUID> excludedNextTransshipmentActId) {
        val nextActs = TRANSSHIPMENT_ACTS.as("next_act");
        val nextActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("next_act_positions");
        val nextActTypes = TRANSSHIPMENT_ACT_TYPES.as("next_act_types");

        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), nextActPositions.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(nextActPositions.VALUE);

        return select(coalesce(sum(convertedPositionAmount), BigDecimal.ZERO).as(VALUE))
                .from(nextActPositions)
                .join(nextActs)
                    .on(nextActPositions.ACT_ID.eq(nextActs.ID))
                .join(nextActTypes)
                    .on(nextActTypes.ID.eq(nextActs.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(UOMS)
                    .on(nextActPositions.UOM_ID.eq(UOMS.ID))
                .where(buildCondition(
                        nextActPositions, nextActTypes, positionShipmentId, excludedNextTransshipmentActId));
    }

    private static Condition buildCondition(TransshipmentActPositions nextActPositions,
                                            TransshipmentActTypes nextActTypes,
                                            Field<UUID> positionShipmentId,
                                            Field<UUID> excludedNextTransshipmentActId) {
        Condition condition = nextActPositions.PREVIOUS_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                .and(nextActPositions.DELETED.isFalse())
                .and(nextActTypes.ACTION_TYPE.notEqual(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE))
                .and(nextActTypes.ACTION_TYPE.notEqual(COMMISSION_ACCEPTANCE.name()))
                .and(nextActTypes.OUTSIDE.isFalse());

        if (positionShipmentId != null) {
            condition = condition.and(nextActPositions.SHIPMENT_ID.eq(positionShipmentId));
        }

        if (excludedNextTransshipmentActId != null) {
            condition = condition.and(nextActPositions.ACT_ID.notEqual(excludedNextTransshipmentActId));
        }

        return condition;
    }
}
