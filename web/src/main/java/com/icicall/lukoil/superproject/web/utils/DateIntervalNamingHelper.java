package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;

@Component
@ViewScoped
public class DateIntervalNamingHelper {

    public String getDateIntervalName(LocalDate dateSince, LocalDate dateTill) {
        return DateUtils.getDateInterval(dateSince, dateTill);
    }
}
