package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType;
import com.icicall.lukoil.superproject.web.plannedorders.PlanningPeriod;
import lombok.val;
import org.jooq.tools.StringUtils;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

import static com.icicall.lukoil.superproject.web.utils.Constants.WHITESPACE;

@Component
public class PlanningPeriodFilterConverter implements WorkplaceFilterConverter<PlanningPeriod> {

    @Override
    public String convertToRaw(PlanningPeriod planningPeriod) {
        return planningPeriod != null
                ? planningPeriod.getStart() + WHITESPACE + planningPeriod.getType()
                : null;
    }

    @Override
    public PlanningPeriod convertToValue(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }

        val periodParts = raw.split(WHITESPACE);

        return PlanningPeriod.of(
                Enum.valueOf(PlanningPeriodType.class, periodParts[1]), YearMonth.parse(periodParts[0]));
    }
}
