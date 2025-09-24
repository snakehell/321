package com.icicall.lukoil.superproject.db.subsoiltracts;

import com.icicall.lukoil.superproject.common.web.planbatches.SubsoilTractVolumeWithLicenceInfo;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicenceStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.val;
import org.jooq.Field;
import org.jooq.JSON;
import org.jooq.Record;
import org.jooq.Select;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_SUBSOIL_TRACT_VOLUMES;
import static com.icicall.lukoil.superproject.db.Tables.SUBSOIL_LICENCES;
import static com.icicall.lukoil.superproject.db.Tables.SUBSOIL_TRACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NAME;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.jsonArray;
import static org.jooq.impl.DSL.jsonArrayAgg;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.jsonbObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.listAgg;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.when;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SubsoilTractsView {
    public static Select<? extends Record> buildLicenseAreaNames(Field<Integer> planBatchId) {
        return select(listAgg(SUBSOIL_TRACTS.NAME, "; ").withinGroupOrderBy(SUBSOIL_TRACTS.NAME).as(NAME))
                .from(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES)
                .join(SUBSOIL_TRACTS)
                    .on(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.SUBSOIL_TRACT_ID.eq(SUBSOIL_TRACTS.ID))
                .where(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID.eq(planBatchId));
    }

    public static Select<? extends Record> buildSubsoilTractVolumeWithLicenceForActs(
            @NonNull Field<UUID> actId,
            @NonNull Field<JSON> subsoilTractsInfoField) {

        val licenceSeries = field("licence_series", String.class);
        val licenceNumber = field("licence_number", Integer.class);
        val licenceType = field("licence_type", String.class);
        val currentSubsoilTractsLicence = buildLastSubsoilLicence(SUBSOIL_TRACTS.ID,
                licenceSeries,
                licenceNumber,
                licenceType);

        return select(
                arrayAggDistinct(
                        jsonbObject(
                                key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractName)
                                        .value(SUBSOIL_TRACTS.NAME),
                                key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceSeries)
                                        .value(currentSubsoilTractsLicence.field(licenceSeries)),
                                key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceNumber)
                                        .value(currentSubsoilTractsLicence.field(licenceNumber)),
                                key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceType)
                                        .value(currentSubsoilTractsLicence.field(licenceType)))
                ).as(subsoilTractsInfoField))
                .from(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES)
                .join(SUBSOIL_TRACTS)
                    .on(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.SUBSOIL_TRACT_ID.eq(SUBSOIL_TRACTS.ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .outerApply(currentSubsoilTractsLicence)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId));
    }

    public static Select<? extends Record> buildSubsoilTractVolumeWithLicence(
            @NonNull Field<Integer> planBatchId,
            @NonNull Field<JSON> subsoilTractsInfoField) {

        val licenceSeries = field("licence_series", String.class);
        val licenceNumber = field("licence_number", Integer.class);
        val licenceType = field("licence_type", String.class);
        val currentSubsoilTractsLicence = buildLastSubsoilLicence(SUBSOIL_TRACTS.ID,
                licenceSeries,
                licenceNumber,
                licenceType);

        return select(
                coalesce(
                        jsonArrayAgg(
                                jsonObject(
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractVolume)
                                                .value(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.QUANTITY),
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractName)
                                                .value(SUBSOIL_TRACTS.NAME),
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceSeries)
                                                .value(currentSubsoilTractsLicence.field(licenceSeries)),
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceNumber)
                                                .value(currentSubsoilTractsLicence.field(licenceNumber)),
                                        key(SubsoilTractVolumeWithLicenceInfo.Fields.subsoilTractLicenceType)
                                                .value(currentSubsoilTractsLicence.field(licenceType)))
                        ).orderBy(SUBSOIL_TRACTS.NAME),
                        jsonArray()
                ).as(subsoilTractsInfoField))
                .from(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES)
                .join(SUBSOIL_TRACTS)
                    .on(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.SUBSOIL_TRACT_ID.eq(SUBSOIL_TRACTS.ID))
                .outerApply(currentSubsoilTractsLicence)
                .where(PLAN_BATCH_SUBSOIL_TRACT_VOLUMES.PLAN_BATCH_ID.eq(planBatchId));
    }

    private static Select<? extends Record> buildLastSubsoilLicence(Field<UUID> subsoilTractId,
                                                             Field<String> licenceSeries,
                                                             Field<Integer> licenceNumber,
                                                             Field<String> licenceType) {
        val statusPriority = when(SUBSOIL_LICENCES.STATUS.eq(SubsoilLicenceStatus.ACTIVE.name()), 1).otherwise(0);

        return select(SUBSOIL_LICENCES.SERIES.as(licenceSeries),
                SUBSOIL_LICENCES.NUMBER.as(licenceNumber),
                SUBSOIL_LICENCES.KIND.as(licenceType))
                .from(SUBSOIL_LICENCES)
                .where(SUBSOIL_LICENCES.TRACT_ID.eq(subsoilTractId))
                .orderBy(statusPriority.desc(), SUBSOIL_LICENCES.END_DATE.desc())
                .limit(1);
    }
}
