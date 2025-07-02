package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.utils.DateUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public interface PlannedOrderPrintedForm {

    int getTotalRowsCount();

    int getTotalColumnsCount();

    String getSheetName();

    String getTemplatePath();

    String getFileNameBundleKey();

    LocalDate getLetterDate();

    default List<String> getFileNameParams() {
        DateTimeFormatter dateFormatter = DateUtils.getDateFormatter(DateUtils.DatePattern.DEFAULT_WITH_DASHES);
        return List.of(dateFormatter.format(getLetterDate()));
    }
}
