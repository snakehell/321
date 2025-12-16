package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentNamingHelper {

    ResourceBundle applicationBundle;
    DocumentInfoNamingHelper documentInfoNamingHelper;

    public String getShipmentName(Collection<ShipmentDto> shipments) {
        if (CollectionUtils.isEmpty(shipments)) {
            return null;
        }

        return shipments.stream()
                .map(this::getShipmentName)
                .collect(Collectors.joining(COMMA));
    }

    public String getShipmentName(ShipmentDto shipment) {
        if (shipment == null) {
            return "";
        }

        String number = shipment.getWaybillNumber();
        String date = DateUtils.getDateFormatter().format(shipment.getShipmentDate());
        String vehicleNumber = shipment.getVehicleNumber();

        return StringUtils.isBlank(number)
                ? MessageFormat.format(applicationBundle.getString("shipmentLabelFormatShort"), date, vehicleNumber)
                : MessageFormat.format(applicationBundle.getString("shipmentLabelFormatLong"),
                    number, date, vehicleNumber);
    }

    public String getShipmentShortName(DocumentInfo documentInfo) {
        return documentInfoNamingHelper.getName(documentInfo,
                () -> MessageFormat.format(applicationBundle.getString("fromDateFormat"), documentInfo.getDate()));
    }
}
