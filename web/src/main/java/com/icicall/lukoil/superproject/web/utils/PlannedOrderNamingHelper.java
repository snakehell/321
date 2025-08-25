package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.plannedorders.PlannedOrderContent;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlannedOrderNamingHelper {
    ResourceBundle applicationBundle;

    public String getPlannedOrderFormattedName(PlannedOrderContent plannedOrderContent) {
        if (plannedOrderContent == null
                || StringUtils.isBlank(plannedOrderContent.getPlannedOrderNumber())
                || plannedOrderContent.getPlannedOrderDate() == null) {
            return "";
        }

        if (plannedOrderContent.isFirstVersion()) {
            return format(applicationBundle.getString("numberFromDateFormat"),
                    plannedOrderContent.getPlannedOrderNumber(),
                    getDateFormatter().format(plannedOrderContent.getPlannedOrderDate()));
        }

        return format(applicationBundle.getString("plannedOrderLabelFormat"),
                plannedOrderContent.getPlannedOrderNumber(),
                getDateFormatter().format(plannedOrderContent.getPlannedOrderDate()),
                plannedOrderContent.getPlannedOrderChangeNumber());
    }
}
