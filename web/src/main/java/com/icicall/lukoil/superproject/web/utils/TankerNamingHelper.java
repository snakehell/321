package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.util.Comparator;

import static com.icicall.lukoil.superproject.common.tankers.TankerNameByDateMatcher.findByDate;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
public class TankerNamingHelper {
    public String getShipmentTankerName(ShipmentDto shipment) {
        if (shipment == null) {
            return "";
        }

        var tanker = shipment.getTanker();
        if (tanker == null) {
            return shipment.getVehicleNumber();
        }

        return getTankerName(tanker, shipment.getShipmentDate());
    }

    public String getTankerloadTankerName(TankerloadDto tankerload) {
        return getTankerloadTankerName(tankerload, false);
    }

    public String getTankerloadTankerName(TankerloadDto tankerload, boolean detailedInfo) {
        if (tankerload == null) {
            return "";
        }

        var tanker = tankerload.getTanker();
        var date = tankerload.resolveTankerloadDateToTankerName();

        return detailedInfo
                ? tanker.getDisplayName(getTankerName(tanker, date))
                : getTankerName(tanker, date);
    }

    public String getTankerName(TankerDto tanker, LocalDate date) {
        return extractField(getTankerNameObject(tanker, date), TankerNameDto::getEnglishName, "");
    }

    public String getTankerName(TankerDto tanker) {
        return getTankerName(tanker, null);
    }

    public static TankerNameDto getTankerNameDto(TankerDto tanker, LocalDate date) {
        return getTankerNameObject(tanker, date);
    }

    private static TankerNameDto getTankerNameObject(TankerDto tanker, LocalDate date) {
        if (tanker == null) {
            return null;
        }

        var tankerNames = tanker.getTankerNames();

        if (tankerNames == null || tankerNames.isEmpty()) {
            return null;
        }

        var lastElement = tankerNames.stream()
                .max(Comparator.comparing(TankerNameDto::getSinceDate))
                .get();

        if (date == null || lastElement.getSinceDate().compareTo(date) <= 0) {
            return lastElement;
        }

        return findByDate(tankerNames, TankerNameDto::getSinceDate, TankerNameDto::getTillDate, date)
                .orElse(null);
    }
}
