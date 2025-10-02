package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.plannedorders.PlannedOrderContent;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlannedOrderNamingHelper {
    DocumentInfoNamingHelper documentInfoNamingHelper;

    public String getPlannedOrderFormattedName(PlannedOrderContent plannedOrderContent) {
        if (plannedOrderContent == null
                || StringUtils.isBlank(plannedOrderContent.getPlannedOrderNumber())
                || plannedOrderContent.getPlannedOrderDate() == null) {
            return "";
        }

        String name = documentInfoNamingHelper.getName(plannedOrderContent);

        return plannedOrderContent.isFirstVersion()
                ? name
                : name + " (" + plannedOrderContent.getPlannedOrderChangeNumber() + ")";
    }
}
