package com.icicall.lukoil.superproject.db.subsoiltracts;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_SUBSOIL_TRACT_VOLUMES;
import static com.icicall.lukoil.superproject.db.Tables.SUBSOIL_TRACTS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NAME;
import static org.jooq.impl.DSL.listAgg;
import static org.jooq.impl.DSL.select;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SubsoilTractsView {
    public static Select<? extends Record> buildLicenseAreaNames(Field<Integer> planBatchId) {
        return select(listAgg(SUBSOIL_TRACTS.NAME, "; ").withinGroupOrderBy(SUBSOIL_TRACTS.NAME).as(NAME))
                .from(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES)
                .join(SUBSOIL_TRACTS)
                    .on(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.SUBSOIL_TRACT_ID.eq(SUBSOIL_TRACTS.ID))
                .where(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID.eq(planBatchId))
                .groupBy(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID);
    }
}
