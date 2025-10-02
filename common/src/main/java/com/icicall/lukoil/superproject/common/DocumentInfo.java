package com.icicall.lukoil.superproject.common;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;

import java.time.LocalDate;

public interface DocumentInfo {

    String getNumber();

    LocalDate getDate();

    default boolean isValid() {
        return !StringUtils.isBlank(getNumber()) && getDate() != null;
    }
}
