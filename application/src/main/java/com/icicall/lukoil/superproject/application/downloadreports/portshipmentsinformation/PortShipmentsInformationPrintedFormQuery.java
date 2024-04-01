package com.icicall.lukoil.superproject.application.downloadreports.portshipmentsinformation;

import com.icicall.lukoil.superproject.common.web.downloadreports.portshipmentsinformation.PortShipmentsInformationPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipmentsinformation.PortShipmentsInformationSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface PortShipmentsInformationPrintedFormQuery {
    List<PortShipmentsInformationPrintedForm> perform(@NonNull PortShipmentsInformationSearchCriteria searchCriteria);
}
