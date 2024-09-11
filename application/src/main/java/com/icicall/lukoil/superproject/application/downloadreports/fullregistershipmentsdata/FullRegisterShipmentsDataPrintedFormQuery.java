package com.icicall.lukoil.superproject.application.downloadreports.fullregistershipmentsdata;

import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsDataSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsPrintedForm;
import lombok.NonNull;

import java.util.ResourceBundle;

public interface FullRegisterShipmentsDataPrintedFormQuery {
    FullRegisterShipmentsPrintedForm perform(@NonNull FullRegisterShipmentsDataSearchCriteria searchCriteria,
                                                   @NonNull ResourceBundle downloadReportBundle);
}
