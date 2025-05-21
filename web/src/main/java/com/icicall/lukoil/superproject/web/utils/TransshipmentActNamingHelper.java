package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActNamingHelper {

    ResourceBundle applicationBundle;

    public String getName(TransshipmentActContent act) {
        return getName(act, applicationBundle);
    }

    public String getName(TransshipmentActContent act, ResourceBundle messageFormats) {
        if (act == null) {
            return "";
        }

        String number = act.getNumber();
        String formattedDate = DateUtils.getDateFormatter().format(act.getDate());

        if (StringUtils.isBlank(number)) {
            return MessageFormat.format(messageFormats.getString("bracketsFormat"), formattedDate);
        }

        return MessageFormat.format(messageFormats.getString("numberFromDateFormat"), number, formattedDate);
    }
}
