package com.icicall.lukoil.superproject.application.portshipments;

import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentsPrintedForm;
import lombok.NonNull;

import java.util.List;

public interface PortShipmentsPrintedFormQuery {
    List<PortShipmentsPrintedForm> perform(@NonNull PortShipmentSearchCriteria searchCriteria);
}
