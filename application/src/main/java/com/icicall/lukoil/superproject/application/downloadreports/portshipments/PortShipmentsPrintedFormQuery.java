package com.icicall.lukoil.superproject.application.downloadreports.portshipments;

import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface PortShipmentsPrintedFormQuery {
    List<PortShipmentsPrintedForm> perform(@NonNull PortShipmentsSearchCriteria searchCriteria);
}
