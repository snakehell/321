package com.icicall.lukoil.superproject.db.inventories;

import com.icicall.lukoil.superproject.application.inventories.AvailableSurplusVolumeFindQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActTypes.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActs.TRANSSHIPMENT_ACTS;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AvailableSurplusVolumeFindQueryImpl implements AvailableSurplusVolumeFindQuery {
    Jooq jooq;

    @Override
    public BigDecimal perform(@NonNull UUID inventoryPositionId, @NonNull List<UUID> excludedActPositionIds) {
        Field<BigDecimal> summedVolume = field("summed_volume", BigDecimal.class);
        var summedVolumeFromActPositions =
                getSummedVolumeFromLinkedActPositions(INVENTORY_POSITIONS.ID, excludedActPositionIds, summedVolume);

        Field<BigDecimal> availableSurplusVolume = INVENTORY_POSITIONS.QUANTITY.minus(
                coalesce(summedVolumeFromActPositions.field(summedVolume), BigDecimal.ZERO));

        var query = jooq.create()
                .select(availableSurplusVolume)
                .from(INVENTORY_POSITIONS)
                .outerApply(summedVolumeFromActPositions)
                .where(INVENTORY_POSITIONS.ID.eq(inventoryPositionId));

        return query.fetchOne(availableSurplusVolume);
    }

    private Select<? extends Record> getSummedVolumeFromLinkedActPositions(Field<UUID> inventoryPositionId,
                                                                           List<UUID> excludedActPositionIds,
                                                                           Field<BigDecimal> summedVolume) {
        val convertedAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        return select(sum(convertedAmount).as(summedVolume))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(UOMS).on(UOMS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.notIn(excludedActPositionIds)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(inventoryPositionId))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull())
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.eq(Boolean.FALSE))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse()));
    }
}
