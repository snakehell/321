package com.icicall.lukoil.superproject.application.downloadreports;

import com.icicall.lukoil.superproject.application.downloadreports.masstransferact.MassTransferActPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.portshipments.PortShipmentsPrintedFormQuery;
import com.icicall.lukoil.superproject.application.downloadreports.tankershipments.TankerShipmentsPrintedFormBuilder;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments.TankerShipmentsSearchCriteria;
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
    TankerShipmentsPrintedFormBuilder tankerShipmentsPrintedFormBuilder;

    public List<PortShipmentsPrintedForm> getPortShipmentsReport(@NotNull PortShipmentsSearchCriteria searchCriteria) {
        return portShipmentsPrintedFormQuery.perform(searchCriteria);
    }

    public MassTransferActPrintedForm getMassTransferActReport(@NotNull MassTransferActSearchCriteria searchCriteria) {
        return massTransferActPrintedFormQuery.perform(searchCriteria);
    }

    public TankerShipmentsPrintedForm getTankerShipmentsReport(@NotNull TankerShipmentsSearchCriteria searchCriteria) {
        return tankerShipmentsPrintedFormBuilder.build(searchCriteria);
    }
}
