package com.icicall.lukoil.superproject.db.freightconditions;

import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionsSearchCriteria;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.springframework.util.StringUtils;

import static com.icicall.lukoil.superproject.db.Tables.FREIGHT_CONDITIONS;
import static org.jooq.impl.DSL.noCondition;

class FreightConditionsInfoView {

    static Condition buildCondition(@NonNull FreightConditionsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(FREIGHT_CONDITIONS.NAME.likeIgnoreCase(template));
        }

        if (searchCriteria.isShowOnlyActive()) {
            condition = condition.and(FREIGHT_CONDITIONS.ACTIVE);
        }

        return condition;
    }
}
