package com.icicall.lukoil.superproject.db.transshipmentacts.actslinkage;

import com.icicall.lukoil.superproject.application.transshipmentacts.actslinkage.HeadPositionsRemainsQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.calculateExpectedTailVolume;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.POSITION_REMAINS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildRemainsInfo;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildShippedVolume;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HeadPositionsRemainsQueryImpl implements HeadPositionsRemainsQuery {

    Jooq jooq;

    @Override
    public Map<UUID, BigDecimal> perform(@NonNull Collection<UUID> positionIds, @NonNull BigDecimal lossCoefficient) {
        val shipped = buildShippedVolume(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID);
        val remainsInfo = buildRemainsInfo(TRANSSHIPMENT_ACT_POSITIONS.ID,
                TRANSSHIPMENT_ACT_POSITIONS.ACT_ID,
                shipped.field(VALUE),
                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID,
                lossCoefficient);

        val remainsField = when(shipped.field(VALUE).isNull(),
                calculateExpectedTailVolume(TRANSSHIPMENT_ACT_POSITIONS.VALUE, lossCoefficient))
                .otherwise(remainsInfo.field(POSITION_REMAINS));

        val query = jooq.create()
                .select(TRANSSHIPMENT_ACT_POSITIONS.ID, remainsField)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .outerApply(shipped)
                .outerApply(remainsInfo)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.in(positionIds));

        return query.fetchMap(TRANSSHIPMENT_ACT_POSITIONS.ID, remainsField);
    }
}
