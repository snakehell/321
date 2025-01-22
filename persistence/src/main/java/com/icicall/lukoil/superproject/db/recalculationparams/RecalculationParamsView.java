package com.icicall.lukoil.superproject.db.recalculationparams;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Record;
import org.jooq.Select;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHLORINE_SALTS_MASS_CONCENTRATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHLORINE_SALTS_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_DENSITY_AT_15_DEGREES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_DENSITY_AT_20_DEGREES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SEDIMENTS_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SULFUR_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.WATER_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.DENSITY_15;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.DENSITY_20;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_SEDIMENTS;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_SULFUR;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_WATER;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.when;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RecalculationParamsView {
    public static Select<? extends Record> buildVolumeWeightRecalcParams() {
        return select(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID.as(ID),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_WATER.name()), VALUE)).as(WATER_MASS_PERCENTAGE),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_CHLORINE_SALTS.name()), VALUE)).as(CHLORINE_SALTS_MASS_PERCENTAGE),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_SEDIMENTS.name()), VALUE)).as(SEDIMENTS_MASS_PERCENTAGE),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_SULFUR.name()), VALUE)).as(SULFUR_MASS_PERCENTAGE),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_CHLORINE_SALTS_MG.name()), VALUE)).as(CHLORINE_SALTS_MASS_CONCENTRATION),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(DENSITY_20.name()), VALUE)).as(OIL_DENSITY_AT_20_DEGREES),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(DENSITY_15.name()), VALUE)).as(OIL_DENSITY_AT_15_DEGREES))
                .from(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS)
                .groupBy(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID);
    }
}
