package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.RiverloadTankerAssignmentConflictQuery;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RiverloadTankerAssignmentConflictQueryImpl implements RiverloadTankerAssignmentConflictQuery {
    Jooq jooq;

    @Override
    public boolean perform(@NonNull RiverloadSearchCriteria searchCriteria) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(TANKERLOADS)
                        .where(TANKERLOADS.DEPARTURE_POINT_ID.eq(searchCriteria.getPortId())
                                .and(TANKERLOADS.BERTH.eq(searchCriteria.getBerths().get(0)))
                                .and(TANKERLOADS.SHIPPING_DATE.eq(searchCriteria.getShippingDate()))
                                .and(TANKERLOADS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentConditionId()))
                                .and(TANKERLOADS.TANKER_ID.notIn(searchCriteria.getTankerIds()))
                                .and(TANKERLOADS.ID.isDistinctFrom(searchCriteria.getRiverloadId()))
                                .andNot(TANKERLOADS.DELETED)));
    }
}
