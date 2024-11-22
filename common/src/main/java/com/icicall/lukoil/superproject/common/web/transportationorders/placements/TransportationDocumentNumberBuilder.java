package com.icicall.lukoil.superproject.common.web.transportationorders.placements;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.YearMonth;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TransportationDocumentNumberBuilder {

    public static String buildFullNumber(TransportationOrderDto transportationOrder,
                                         TransportationDocumentType transportationDocuments) {

        return buildFullNumber(null, transportationOrder, transportationDocuments);
    }

    public static String buildFullNumber(CargoType cargoType,
                                         TransportationOrderDto transportationOrder,
                                         TransportationDocumentType transportationDocuments) {
        ResourceBundle transportationOrderPlacementBundle = ResourceBundle
                .getBundle("com.icicall.lukoil.superproject.web.TransportationOrderPlacement");

        Integer outgoingNumber = transportationOrder.getOutgoingNumber();
        YearMonth shippingPeriod = transportationOrder.getShippingPeriod();

        if (outgoingNumber == null) {
            return "";
        }

        String prefixNumber;
        String orderChangeNumber;

        if (transportationDocuments == TransportationDocumentType.REFINERY_CONFIRMATION) {
            prefixNumber = transportationOrderPlacementBundle.getString("refineryConfirmation");

            orderChangeNumber = transportationOrder.getConfirmationChangeNumber() > 0
                    ? String.format("/%s", transportationOrder.getConfirmationChangeNumber())
                    : "";
        } else {
            prefixNumber = cargoType == CargoType.OIL
                    ? transportationOrderPlacementBundle.getString("oilShort")
                    : transportationOrderPlacementBundle.getString("oilProductOutgoingNumber");

            orderChangeNumber = transportationOrder.getChangeNumber() > 0
                    ? String.format("/%s", transportationOrder.getChangeNumber())
                    : "";
        }

        if (transportationOrder.getTransportationOrderType() == TransportationOrderType.MULTIPLE) {
            return String.format("%s - %s - %s%s",
                    prefixNumber.toLowerCase(),
                    getDateFormatter(DateUtils.DatePattern.MM).format(shippingPeriod),
                    outgoingNumber,
                    orderChangeNumber);
        }

        return String.format("%s-%s-%s%s",
                prefixNumber,
                getDateFormatter(DateUtils.DatePattern.MM).format(shippingPeriod),
                outgoingNumber,
                orderChangeNumber);
    }

    public enum TransportationDocumentType {
        TRANSPORTATION_ORDER,
        REFINERY_CONFIRMATION
    }
}
