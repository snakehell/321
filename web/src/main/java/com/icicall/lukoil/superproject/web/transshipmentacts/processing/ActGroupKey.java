package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.Value;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation.RECEIPT;

@Value
class ActGroupKey {
    String number;
    LocalDate date;
    RouteNode transshipmentPoint;
    RouteNode destinationPoint;
    MaterialTechnicalResource material;
    String vehicleNumber;

    boolean isValid() {
        return StringUtils.hasText(number) && date != null;
    }

    static ActGroupKey buildDrainKey(TransshipmentActData transshipmentActData) {
        return new ActGroupKey(transshipmentActData.getActNumber(RECEIPT).getValue(),
                transshipmentActData.getActDate(RECEIPT).getValue(),
                transshipmentActData.getActTransshipmentPoint(RECEIPT).getValue(),
                transshipmentActData.getActDestinationPoint(RECEIPT),
                transshipmentActData.getActMaterial(RECEIPT).getValue(),
                null);
    }

    static ActGroupKey buildLoadKey(TransshipmentActData transshipmentActData) {
        return new ActGroupKey(transshipmentActData.getActNumber(DISPATCH).getValue(),
                transshipmentActData.getActDate(DISPATCH).getValue(),
                transshipmentActData.getActTransshipmentPoint(DISPATCH).getValue(),
                transshipmentActData.getActDestinationPoint(DISPATCH),
                transshipmentActData.getActMaterial(DISPATCH).getValue(),
                transshipmentActData.getLoadingVehicleNumber());
    }
}
