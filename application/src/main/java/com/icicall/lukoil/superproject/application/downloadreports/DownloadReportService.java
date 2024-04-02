package com.icicall.lukoil.superproject.application.downloadreports;

import com.icicall.lukoil.superproject.application.downloadreports.portshipments.PortShipmentsPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DownloadReportService {

    PortShipmentsPrintedFormQuery portShipmentsPrintedFormQuery;

    public List<PortShipmentsPrintedForm> getPortShipmentsReport(@NotNull PortShipmentsSearchCriteria searchCriteria) {
        return portShipmentsPrintedFormQuery.perform(searchCriteria);
    }
}
