package com.icicall.lukoil.superproject.db.signingconditions;

import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionsSearchCriteria;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.springframework.util.StringUtils;

import static com.icicall.lukoil.superproject.db.Tables.SIGNING_CONDITIONS;
import static org.jooq.impl.DSL.noCondition;

class SigningConditionsInfoView {

    static Condition buildCondition(@NonNull SigningConditionsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(SIGNING_CONDITIONS.NAME.likeIgnoreCase(template));
        }

        if (searchCriteria.isShowOnlyActive()) {
            condition = condition.and(SIGNING_CONDITIONS.ACTIVE);
        }

        return condition;
    }
}
