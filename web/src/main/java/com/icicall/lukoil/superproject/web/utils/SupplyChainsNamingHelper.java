package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainReportDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyChainsNamingHelper {

    ResourceBundle applicationBundle;

    public String getDocumentType(SupplyChainReportDto item) {
        if (item.isActPosition()) {
            return item.getActType().getName();
        }

        if (item.isShortage() || item.isSurplus()) {
            return applicationBundle.getString("inventoryAct");
        }

        if (item.isShipment()) {
            return applicationBundle.getString("refineryShipment");
        }

        throw new IllegalStateException("Unknown document type");
    }
}
