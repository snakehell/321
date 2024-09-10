package com.icicall.lukoil.superproject.db.buyerrequirements;

import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.springframework.util.StringUtils;

import static com.icicall.lukoil.superproject.db.Tables.BUYER_REQUIREMENTS;
import static org.jooq.impl.DSL.noCondition;

class BuyerRequirementInfoView {
    static Condition buildCondition(@NonNull BuyerRequirementSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(BUYER_REQUIREMENTS.NAME.likeIgnoreCase(pattern));
        }

        if (StringUtils.hasText(searchCriteria.getRequirementTextTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getRequirementTextTemplate());
            condition = condition.and(BUYER_REQUIREMENTS.REQUIREMENT_TEXT.likeIgnoreCase(pattern));
        }

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(BUYER_REQUIREMENTS.ACTIVE.isTrue());
        }

        return condition;
    }
}
