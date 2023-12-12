package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.VolumeWeightRecalcParamFindByAdditionalDocumentQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.OilQualityIndicatorConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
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
    public List<VolumeWeightRecalculationParamDto> perform(@NonNull UUID excludedActId,
                                                           @NonNull String type,
                                                           @NonNull String number,
                                                           @NonNull LocalDate date) {
        val oilQualityIndicatorConverter = new OilQualityIndicatorConverter();

        var transshipmentActByAdditionalDocument =
                selectTransshipmentActByAdditionalDocument(excludedActId, type, number, date);

        var query = jooq.create()
                .select(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ID,
                        TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE,
                        TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.VALUE,
                        UOMS.ID,
                        UOMS.CODE,
                        UOMS.NAME,
                        TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.STRING_VALUE)
                .from(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS)
                .join(transshipmentActByAdditionalDocument)
                .on(transshipmentActByAdditionalDocument.field(ID)
                        .eq(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID))
                .leftJoin(UOMS).on(UOMS.ID.eq(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.UOM_ID));

        return query.fetch(r -> VolumeWeightRecalculationParamDto.builder()
                .id(r.get(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ID))
                .qualityIndicator(
                        r.get(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE, oilQualityIndicatorConverter))
                .stringValue(r.get(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.STRING_VALUE))
                .value(r.get(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.VALUE))
                .uom(UomDto.builder()
                        .id(r.get(UOMS.ID))
                        .code(r.get(UOMS.CODE))
                        .name(r.get(UOMS.NAME))
                        .build())
                .build());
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
