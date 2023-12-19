package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.StringJoiner;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
public class PlanBatchNamingHelper {

    public String getPlanBatchName(PlanBatchDto planBatch) {
        if (planBatch == null) {
            return null;
        }

        StringJoiner joiner = new StringJoiner(", ");

        joiner.add(planBatch.getId().toString());
        joiner.add(planBatch.getShippingPeriod().toString());

        String routeTelegramNumber = extractField(planBatch.getTransportationOrder(),
                TransportationOrderDto::getRouteTelegramNumber);
        if (!StringUtils.isBlank(routeTelegramNumber)) {
            joiner.add(routeTelegramNumber);
        }

        return joiner.toString();
    }
}
