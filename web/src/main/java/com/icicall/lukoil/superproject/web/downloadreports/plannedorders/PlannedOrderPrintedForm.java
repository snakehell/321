package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import java.util.List;

public interface PlannedOrderPrintedForm {

    int getTotalRowsCount();

    int getTotalColumnsCount();

    String getSheetName();

    String getTemplatePath();

    String getFileNameBundleKey();

    List<String> getFileNameParams();
}
