package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.VolumeWeightRecalcParamFindByAdditionalDocumentQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.VolumeWeightRecalculationParam;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_ADDITIONAL_DOCS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VolumeWeightRecalcParamFindByAdditionalDocumentQueryImpl
        implements VolumeWeightRecalcParamFindByAdditionalDocumentQuery {

    Jooq jooq;

    @Override
    public List<VolumeWeightRecalculationParam> perform(@NonNull UUID excludedActId,
                                                           @NonNull String type,
                                                           @NonNull String number,
                                                           @NonNull LocalDate date) {
        var transshipmentActByAdditionalDocument =
                selectTransshipmentActByAdditionalDocument(excludedActId, type, number, date);

        var query = jooq.create()
                .select()
                .from(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS)
                .join(transshipmentActByAdditionalDocument)
                .on(transshipmentActByAdditionalDocument.field(ID)
                        .eq(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID))
                .leftJoin(UOMS).on(UOMS.ID.eq(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.UOM_ID));

        return jooq.fetch(query, VolumeWeightRecalculationParam.class);
    }

    private Select<? extends Record> selectTransshipmentActByAdditionalDocument(@NonNull UUID excludedActId,
                                                                                @NonNull String type,
                                                                                @NonNull String number,
                                                                                @NonNull LocalDate date) {
        return select(TRANSSHIPMENT_ACTS.ID.as(ID))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS).on(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID
                        .eq(TRANSSHIPMENT_ACTS.ID))
                .where(TRANSSHIPMENT_ACTS.ID.notEqual(excludedActId)
                        .and(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.TYPE.eq(type))
                        .and(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.NUMBER.equalIgnoreCase(number))
                        .and(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.DATE.eq(date)))
                .orderBy(TRANSSHIPMENT_ACTS.NUMBER.desc(), TRANSSHIPMENT_ACTS.DATE.desc())
                .limit(1);
    }
}
