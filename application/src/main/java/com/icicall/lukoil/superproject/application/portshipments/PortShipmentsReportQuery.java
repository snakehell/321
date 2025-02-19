package com.icicall.lukoil.superproject.application.portshipments;

import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentReportDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface PortShipmentsReportQuery {
    List<PortShipmentReportDto> perform(@NonNull PortShipmentSearchCriteria searchCriteria);
}
