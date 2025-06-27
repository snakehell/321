package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.function.BooleanSupplier;

import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.isValueChanged;

@Component
@ViewScoped
public class PlannedOrderHighlighter implements Serializable {

    public String getStyleClass(boolean correction, PlannedOrderItemDto item) {
        if (item.isDisabled() && item.getAmount() != null) {
            return "outdated";
        }

        return getCorrectionStyleClass(correction, item::isChanged);
    }

    public String getCorrectionStyleClass(boolean correction,
                                          BooleanSupplier changed) {

        return isValueChanged(correction, changed)
                ? "notification-indicator"
                : "";
    }
}
