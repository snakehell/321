package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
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
public class TransshipmentActNamingHelper {

    ResourceBundle transshipmentActsBundle;

    public String getActName(TransshipmentActDto act) {
        if (act == null) {
            return "";
        }

        return String.format(transshipmentActsBundle.getString("transshipmentActLabelFormat"),
                act.getNumber(),
                DateUtils.getDateFormatter().format(act.getDate()));
    }
}
