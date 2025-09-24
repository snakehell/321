package com.icicall.lukoil.superproject.db.transshipmentacts;

import lombok.NonNull;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

public class TransshipmentActPositionsAdditionalVolumeView {

    public static Select<? extends Record> buildTransshipmentActPositionsAdditionalVolumes(Field<UUID> actPositionId) {
        return select((max(when(UOMS.CODE.eq(TON),
                        TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(MASS_GOST),
                      (max(when(UOMS.CODE.eq(TON_GROSS),
                              TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(MASS_GROSS),
                      (max(when(UOMS.CODE.eq(BARREL),
                              TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID.eq(UOMS.ID))
                .where(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID.eq(actPositionId));
    }

    public static Select<? extends Record> buildTransshipmentActAdditionalVolumes(@NonNull Field<UUID> actId) {
        return select((sum(when(UOMS.CODE.eq(TON),
                        TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(MASS_GOST),
                (sum(when(UOMS.CODE.eq(TON_GROSS),
                        TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(MASS_GROSS),
                (sum(when(UOMS.CODE.eq(BARREL),
                        TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE))).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID.eq(UOMS.ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId));
    }
}
