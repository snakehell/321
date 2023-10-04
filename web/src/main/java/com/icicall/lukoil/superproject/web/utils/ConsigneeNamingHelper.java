package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConsigneeNamingHelper {
    ResourceBundle applicationBundle;

    public String getConsigneeFullName(TransportationOrderDto transportationOrder) {
        if (transportationOrder == null) {
            return "";
        }

        String consigneeName = extractField(transportationOrder.getConsignee(), CounterpartyDto::getName, "");

        if (transportationOrder.getSubConsignee() == null) {
            return consigneeName;
        }

        return String.format("%s %s %s",
                transportationOrder.getSubConsignee().getName(),
                applicationBundle.getString("forLowerCase"),
                consigneeName);
    }
}
