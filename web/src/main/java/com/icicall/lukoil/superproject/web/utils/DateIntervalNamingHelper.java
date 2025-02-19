package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DateIntervalNamingHelper {

    public String getDateIntervalName(LocalDate dateSince, LocalDate dateTill) {
        return DateUtils.getDateInterval(dateSince, dateTill, true);
    }

    public String getDateIntervalNameWithoutYear(LocalDate dateSince, LocalDate dateTill) {
        return DateUtils.getDateInterval(dateSince, dateTill, false);
    }
}
