package com.icicall.lukoil.superproject.db.transshipmentacts;

import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.when;

public class TransshipmentActPositionsAdditionalVolumeView {
    public static final Field<UUID> POSITION_ID = field("position_id", UUID.class);
    public static final Field<BigDecimal> GOST_VOLUME = field("gost_volume", BigDecimal.class);
    public static final Field<BigDecimal> GROSS_VOLUME = field("gross_volume", BigDecimal.class);
    public static final Field<BigDecimal> BARREL_VOLUME = field("barrel_volume", BigDecimal.class);

    public static Select<? extends Record> buildTransshipmentActPositionsAdditionalVolumes() {
        return select(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID.as(POSITION_ID),
                (max(when(UOMS.CODE.eq(TON),
                        TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(GOST_VOLUME),
                (max(when(UOMS.CODE.eq(TON_GROSS),
                        TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(GROSS_VOLUME),
                (max(when(UOMS.CODE.eq(BARREL),
                        TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID.eq(UOMS.ID))
                .groupBy(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID);
    }
}
