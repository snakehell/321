package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.val;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.function.BooleanSupplier;

import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.isValueChanged;

@Component
@ViewScoped
public class PlannedOrderHighlighter implements Serializable {

    public String getStyleClass(PlannedOrderItemDto item) {
        if (item == null) {
            return "";
        }

        return item.isDisabled() && item.getAmount() != null
                ? "outdated"
                : "";
    }

    public String getStyleClass(boolean correction, PlannedOrderItemDto item) {
        val styleClass = getStyleClass(item);

        return !StringUtils.isBlank(styleClass)
                ? styleClass
                : getCorrectionStyleClass(correction, item::isChanged);
    }

    public String getCorrectionStyleClass(boolean correction,
                                          BooleanSupplier changed) {

        return isValueChanged(correction, changed)
                ? "notification-indicator"
                : "";
    }

    public String getMobileLeftoversUsageCellStyleClass(BigDecimal producerRouteNodeSum) {
        return producerRouteNodeSum != null && producerRouteNodeSum.signum() < 0
                ? "notification-indicator"
                : "";
    }
}
