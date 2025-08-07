package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import lombok.val;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_SEPARATOR;

public interface PlannedOrderPrintedForm {

    int getTotalRowsCount();

    int getTotalColumnsCount();

    String getSheetName();

    String getTemplatePath();

    String getFileNameBundleKey();

    LocalDate getLetterDate();

    LocalDate getChangedDate();

    String getOutgoingNumber();

    String getChangedOutgoingNumber();

    default ResourceBundle getBundle() {
        return ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.PlannedOrderPrintedForm");
    }

    default List<String> getFileNameParams() {
        DateTimeFormatter dateFormatter = DateUtils.getDateFormatter(DateUtils.DatePattern.DEFAULT_WITH_DASHES);
        return List.of(dateFormatter.format(getLetterDate()));
    }

    @SuppressWarnings("unused")
    default String getOutgoingNumberDataHeader() {
        val mainHeader = String.format(getBundle().getString("outgoingNumberHeaderTemplate"),
                getOutgoingNumber(),
                DateUtils.getDateFormatter().format(getLetterDate()));

        return Optional.ofNullable(getChangedDate())
                .map(changedDate -> String.format(getBundle().getString("changedOutgoingNumberHeaderTemplate"),
                        getChangedOutgoingNumber(),
                        DateUtils.getDateFormatter().format(changedDate)))
                .map(changedHeader -> String.join(LINE_SEPARATOR, mainHeader, changedHeader))
                .orElse(mainHeader);
    }
}
