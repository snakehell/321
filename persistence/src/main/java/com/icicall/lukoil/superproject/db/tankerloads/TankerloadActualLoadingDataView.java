package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.TransshipmentActPositionsAdditionalVolumeView.buildTransshipmentActPositionsAdditionalVolumes;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.POSITION_ID;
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

    /**
     * Select, содержащий данные по отгрузке танкера для танкерной номинации.
     */
    public static Select<? extends Record> buildActualLoadingDataJoin(Field<UUID> tankerloadId) {
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);
        val positionsAmount = buildTransshipmentActPositionsAdditionalVolumes();

        return select(min(TRANSSHIPMENT_ACTS.DATE).as(LOADING_DATE),
                        min(TRANSSHIPMENT_ACTS.DATE)
                                .filterWhere(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse()).as(LOADING_DATE_NON_OUTSIDE),
                        sum(convertedPositionAmount).as(SHIPPED_VOLUME),
                        sum(positionsAmount.field(MASS_GROSS)).as(MASS_GROSS),
                        sum(positionsAmount.field(BARREL_VOLUME)).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(positionsAmount)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID
                            .eq(positionsAmount.field(POSITION_ID)))
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(tankerloadId)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                        .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA)));
    }
}
