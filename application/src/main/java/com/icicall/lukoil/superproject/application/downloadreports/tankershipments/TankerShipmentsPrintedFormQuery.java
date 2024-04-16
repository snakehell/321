package com.icicall.lukoil.superproject.application.downloadreports.tankershipments;

import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentFlatRow;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface TankerShipmentsPrintedFormQuery {
    List<TankerShipmentFlatRow> perform(@NonNull TankerShipmentsSearchCriteria searchCriteria);
}
