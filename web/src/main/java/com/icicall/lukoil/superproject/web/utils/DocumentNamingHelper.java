package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentNamingHelper {

    ResourceBundle applicationBundle;

    public String format(String number, LocalDate date) {
        if (StringUtils.isBlank(number) && date == null) {
            return "";
        }

        if (date == null) {
            return String.format("№ %s", number);
        }

        String formattedDate = date.format(DateUtils.getDateFormatter());

        return String.format("№ %s %s %s %s",
                number,
                applicationBundle.getString("sinceDate"),
                formattedDate,
                applicationBundle.getString("yearShort"));
    }
}
