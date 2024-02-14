package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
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
public class UomLabelNamingHelper {

    ResourceBundle applicationBundle;

    public String getUomLabel(UomDto uom) {
        if (uom == null) {
            return "";
        }

        return getUomLabel(uom.getCode());
    }

    public String getUomLabel(String uomCode) {
        if (uomCode == null) {
            return "";
        }

        switch (uomCode) {
            case KsssCodeConstants.Uom.TON:
                return applicationBundle.getString("gost");
            case KsssCodeConstants.Uom.TON_ASTM:
                return applicationBundle.getString("astm");
            default:
                return "";
        }
    }
}
