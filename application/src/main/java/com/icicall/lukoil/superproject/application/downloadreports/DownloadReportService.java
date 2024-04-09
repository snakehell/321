package com.icicall.lukoil.superproject.application.downloadreports;

import com.icicall.lukoil.superproject.application.downloadreports.masstransferact.MassTransferActPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.portshipments.PortShipmentsPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActSearchCriteria;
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
    MassTransferActPrintedFormQuery massTransferActPrintedFormQuery;

    public List<PortShipmentsPrintedForm> getPortShipmentsReport(@NotNull PortShipmentsSearchCriteria searchCriteria) {
        return portShipmentsPrintedFormQuery.perform(searchCriteria);
    }

    public MassTransferActPrintedForm getMassTransferActReport(@NotNull MassTransferActSearchCriteria searchCriteria) {
        return massTransferActPrintedFormQuery.perform(searchCriteria);
    }
}
