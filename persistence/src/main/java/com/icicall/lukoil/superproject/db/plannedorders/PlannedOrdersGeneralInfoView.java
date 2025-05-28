package com.icicall.lukoil.superproject.db.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jooq.Condition;

import static com.icicall.lukoil.superproject.db.Tables.PLANNED_ORDERS;
import static org.jooq.impl.DSL.noCondition;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class PlannedOrdersGeneralInfoView {

    static Condition buildCondition(@NonNull PlannedOrdersSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getPeriod() != null) {
            condition = condition.and(PLANNED_ORDERS.PERIOD.eq(searchCriteria.getPeriod().atDay(1)));
        }

        if (searchCriteria.getType() != null) {
            condition = condition.and(PLANNED_ORDERS.TYPE.eq(searchCriteria.getType().name()));
        }

        if (searchCriteria.getVersion() != null) {
            condition = condition.and(PLANNED_ORDERS.CHANGE_NUMBER.eq(searchCriteria.getVersion()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(PLANNED_ORDERS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getIdToExclude() != null) {
            condition = condition.and(PLANNED_ORDERS.ID.notEqual(searchCriteria.getIdToExclude()));
        }

        return condition;
    }
}
