package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.counterparties.ConsigneeNaming;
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
public class ConsigneeNamingHelper implements ConsigneeNaming {
    ResourceBundle applicationBundle;

    public String getConsigneeFullName(TransportationOrderDto transportationOrder) {
        if (transportationOrder == null) {
            return "";
        }

        String consigneeName = extractField(transportationOrder.getConsignee(),
                c -> c.getDisplayName(false, transportationOrder.getCreationDate()),
                "");

        if (transportationOrder.getSubConsignee() == null) {
            return consigneeName;
        }

        String subConsigneeName = transportationOrder.getSubConsignee()
                .getDisplayName(false, transportationOrder.getCreationDate());
        return getConsigneeFullName(subConsigneeName, consigneeName);
    }

    @Override
    public String getConsigneeFullName(String subConsigneeName, String consigneeName) {
        if (subConsigneeName == null) {
            return consigneeName;
        }

        return String.format("%s %s %s",
                subConsigneeName,
                applicationBundle.getString("forLowerCase"),
                consigneeName);
    }
}
