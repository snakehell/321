package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.HeadActPositionShippedVolumeCalculationQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.transshipmentacts.NextTransshipmentActsInfoView.buildNextActsInfo;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HeadActPositionShippedVolumeCalculationQueryImpl implements HeadActPositionShippedVolumeCalculationQuery {

    Jooq jooq;

    @Override
    public BigDecimal perform(UUID positionId) {
        val nextActsInfo = buildNextActsInfo(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID);

        val query = jooq.create()
                .select(nextActsInfo.field(VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .outerApply(nextActsInfo)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(positionId));

        return query.fetchOne(nextActsInfo.field(VALUE));
    }
}
