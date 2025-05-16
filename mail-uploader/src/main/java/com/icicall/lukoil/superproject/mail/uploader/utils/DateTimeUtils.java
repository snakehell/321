package com.icicall.lukoil.superproject.mail.uploader.utils;

import lombok.experimental.UtilityClass;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@UtilityClass
public class DateTimeUtils {

    public Date convertToDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return convertToDate(date.atStartOfDay());
    }

    public Date convertToDate(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return convertToDate(dateTime
                .atZone(ZoneId.systemDefault())
                .toInstant());
    }

    public Date convertToDate(Instant instant) {
        if (instant == null) {
            return null;
        }
        return Date.from(instant);
    }

    public LocalDateTime convertToLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }

        if (date instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) date).toLocalDateTime();
        } else {
            return Instant.ofEpochMilli(date.getTime())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
        }
    }
}
