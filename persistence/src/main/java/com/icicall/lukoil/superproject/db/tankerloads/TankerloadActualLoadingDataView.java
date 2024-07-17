package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.SelectJoinStep;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

/**
 * Подзапрос, выдающий данные по фактической отгрузке по танкерным номинациям.
 */
public class TankerloadActualLoadingDataView {
    public static final Field<LocalDate> LOADING_DATE = field("loading_date", LocalDate.class);
    public static final Field<LocalDate> LOADING_DATE_NON_OUTSIDE = field("loading_date_non_outside", LocalDate.class);
    public static final Field<BigDecimal> SHIPPED_VOLUME = field("shipped_volume", BigDecimal.class);
    private static final TransshipmentActs PREVIOUS_ACTS = TRANSSHIPMENT_ACTS.as("previous_acts");

    /**
     * Select, содержащий данные по отгрузке танкера для танкерной номинации.
     */
    public static Select<? extends Record> buildActualLoadingDataJoin(Field<UUID> tankerloadId) {
        return buildActualLoadingDataSelect()
                .where(buildCondition(tankerloadId));
    }

    /**
     * Select, содержащий данные по отгрузке танкера для танкерной номинации с учетом ограничений пользователя.
     * Данный метод не содержит ограничения по типу груза, так как в случае его несовпадения
     * корректнее не выгружать данные вовсе (т.е. из основного запроса), а не ограничивать данные лишь в подзапросе.
     */
    public static Select<? extends Record> buildActualLoadingDataJoinWithRestrictions(
            Field<UUID> tankerloadId, @NonNull String username) {

        return buildActualLoadingDataSelect()
                .leftJoin(PREVIOUS_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(PREVIOUS_ACTS.ID))
                .leftJoin(SHIPMENTS)
                    .on(SHIPMENTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                .leftJoin(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(INVENTORY_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .where(buildCondition(tankerloadId)
                        .and(buildUserRestrictionsCondition(username)));
    }

    private static SelectJoinStep<? extends Record> buildActualLoadingDataSelect() {
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);
        val gross = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("gross");
        val barrel = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("barrel");

        return select(min(TRANSSHIPMENT_ACTS.DATE).as(LOADING_DATE),
                        min(TRANSSHIPMENT_ACTS.DATE)
                                .filterWhere(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse()).as(LOADING_DATE_NON_OUTSIDE),
                        sum(convertedPositionAmount).as(SHIPPED_VOLUME),
                        sum(gross.VALUE).as(MASS_GROSS),
                        sum(barrel.VALUE).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(gross)
                    .on(gross.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(gross.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(TON_GROSS)))))
                .leftJoin(barrel)
                    .on(barrel.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(barrel.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(BARREL)))))
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID));
    }

    private static Condition buildCondition(Field<UUID> tankerloadId) {
        return TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(tankerloadId)
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA));
    }

    private static Condition buildUserRestrictionsCondition(@NonNull String username) {
        return buildUserRestrictionCondition(username,
                SHIPMENT_CONDITIONS.ID,
                UUID.class,
                UserRestrictionType.SHIPMENT_CONDITION)
                .and(buildUserRestrictionCondition(username,
                        coalesce(SHIPMENTS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID, INVENTORY_POSITIONS.REFINERY_ID),
                        UUID.class,
                        UserRestrictionType.PRODUCER))
                .and(permittedRouteNodeCondition(username,
                        coalesce(PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID,
                                SHIPMENTS.DEPARTURE_STATION_ID,
                                PLAN_BATCHES.DEPARTURE_POINT_ID,
                                INVENTORIES.TRANSSHIPMENT_POINT_ID),
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID));
    }
}
