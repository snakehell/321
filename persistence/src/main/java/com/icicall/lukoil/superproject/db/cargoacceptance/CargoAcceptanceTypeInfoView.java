package com.icicall.lukoil.superproject.db.cargoacceptance;

import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeSearchCriteria;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.springframework.util.StringUtils;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_ACCEPTANCE_TYPES;
import static org.jooq.impl.DSL.noCondition;

class CargoAcceptanceTypeInfoView {

    static Condition buildCondition(@NonNull CargoAcceptanceTypeSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(CARGO_ACCEPTANCE_TYPES.NAME.likeIgnoreCase(template));
        }

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(CARGO_ACCEPTANCE_TYPES.ACTIVE.isTrue());
        }

        return condition;
    }
}
