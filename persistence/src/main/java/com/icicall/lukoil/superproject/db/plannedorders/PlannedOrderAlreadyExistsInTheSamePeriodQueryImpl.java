package com.icicall.lukoil.superproject.db.plannedorders;

import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderAlreadyExistsInTheSamePeriodQuery;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.db.Tables.PLANNED_ORDERS;
import static com.icicall.lukoil.superproject.db.plannedorders.PlannedOrdersGeneralInfoView.buildCondition;
import static org.jooq.impl.DSL.selectFrom;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlannedOrderAlreadyExistsInTheSamePeriodQueryImpl
        implements PlannedOrderAlreadyExistsInTheSamePeriodQuery {
    Jooq jooq;

    @Override
    public boolean perform(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        var query = selectFrom(PLANNED_ORDERS)
                .where(buildCondition(searchCriteria));
        return jooq.create().fetchExists(query);
    }
}
