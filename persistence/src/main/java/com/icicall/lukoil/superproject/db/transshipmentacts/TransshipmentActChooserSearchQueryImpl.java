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
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.NextTransshipmentActsInfoView.buildNextActsInfo;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.selectOne;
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

        if (searchCriteria.getActTypeId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(
                    searchCriteria.getActTypeId()));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(
                    searchCriteria.getShipmentConditionId()));
        }

        if (searchCriteria.getMaterialId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(searchCriteria.getMaterialId()));
        }

        if (searchCriteria.isRestricted() || searchCriteria.isOnlyActive()) {
            condition = condition.and(addPositionCondition(searchCriteria));
        }

        return condition;
    }

    private Condition addPositionCondition(TransshipmentActSearchCriteria searchCriteria) {
        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID);

        if (searchCriteria.isRestricted()) {
            condition = condition.and(buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                    coalesce(SHIPMENTS.REFINERY_ID, INVENTORY_POSITIONS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID),
                    PLAN_BATCHES.SALES_PLACE_ID));
        }

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse());
        }

        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .where(condition));
    }
}
