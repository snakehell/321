package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;

/**
 * Подзапрос, выдающий данные по фактической отгрузке по танкерным номинациям.
 */
public class TankerloadActualLoadingDataView {
    public static final Field<LocalDate> LOADING_DATE = field("loading_date", LocalDate.class);
    public static final Field<BigDecimal> SHIPPED_VOLUME = field("shipped_volume", BigDecimal.class);

    /**
     * Select, содержащий данные по отгрузке танкера для танкерной номинации.
     */
    public static Select<? extends Record> buildActualLoadingDataJoin(Field<UUID> tankerloadId) {
        return select(min(TRANSSHIPMENT_ACTS.DATE).as(LOADING_DATE),
                        sum(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE).as(SHIPPED_VOLUME))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS).on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(PLAN_BATCHES).on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .join(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID))
                .join(UOMS).on(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID.eq(UOMS.ID))
                .join(SHIPMENT_CONDITIONS).on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .where(PLAN_BATCHES.TANKERLOAD_ID.eq(tankerloadId)
                        .and(UOMS.CODE.eq(KsssCodeConstants.Uom.TON))
                        .and(TRANSSHIPMENT_ACTS.OPERATION.eq(Operation.DISPATCH.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA)));
    }
}
