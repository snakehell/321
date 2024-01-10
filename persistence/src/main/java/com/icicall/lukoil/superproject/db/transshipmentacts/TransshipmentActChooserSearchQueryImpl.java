package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActChooserSearchQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.NextTransshipmentActsInfoView.buildNextActsInfo;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActChooserSearchQueryImpl implements TransshipmentActChooserSearchQuery {

    Jooq jooq;

    @Override
    public List<TransshipmentActChooserDto> perform(@NonNull TransshipmentActSearchCriteria searchCriteria) {
        val nextActs = buildNextActsInfo();

        return jooq.create()
                .select(TRANSSHIPMENT_ACTS.ID,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        TRANSSHIPMENT_ACTS.DATE,
                        TRANSSHIPMENT_ACTS.VALUE,
                        UOMS.CODE,
                        nextActs.field(VALUE))
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACTS.UOM_ID.eq(UOMS.ID))
                .outerApply(nextActs)
                .where(buildCondition(searchCriteria, nextActs))
                .fetch(r -> {
                    String uomCode = r.get(UOMS.CODE);
                    BigDecimal volume = Optional.ofNullable(r.get(TRANSSHIPMENT_ACTS.VALUE))
                            .map(v -> v.multiply(getConversionRate(uomCode, TON)))
                            .orElse(BigDecimal.ZERO);
                    BigDecimal nextActsVolume = r.get(nextActs.field(VALUE));
                    BigDecimal remains = volume.subtract(nextActsVolume);

                    return TransshipmentActChooserDto.builder()
                            .id(r.get(TRANSSHIPMENT_ACTS.ID))
                            .number(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                            .date(r.get(TRANSSHIPMENT_ACTS.DATE))
                            .volume(volume)
                            .remains(remains)
                            .build();
                });
    }

    private Condition buildCondition(TransshipmentActSearchCriteria searchCriteria,
                                     Select<? extends Record> nextActs) {
        Condition condition = when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACTS.VALUE.multiply(getConversionRate(KG, TON)))
                .otherwise(TRANSSHIPMENT_ACTS.VALUE).gt(nextActs.field(VALUE));

        if (StringUtils.hasText(searchCriteria.getNumber())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNumber());

            condition = condition.and(TRANSSHIPMENT_ACTS.NUMBER.likeIgnoreCase(template));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getDateSince() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getDateSince()));
        }

        if (searchCriteria.getDateTill() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getDateTill()));
        }

        if (searchCriteria.getActType() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(
                    searchCriteria.getActType().getId()));
        }

        if (searchCriteria.getShipmentCondition() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(
                    searchCriteria.getShipmentCondition().getId()));
        }

        if (searchCriteria.getMaterialId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(searchCriteria.getMaterialId()));
        }

        return condition;
    }
}
