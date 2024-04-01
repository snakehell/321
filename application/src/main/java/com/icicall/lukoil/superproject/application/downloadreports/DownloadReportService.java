package com.icicall.lukoil.superproject.application.downloadreports;

import com.icicall.lukoil.superproject.application.downloadreports.portshipmentsinformation.PortShipmentsInformationPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipmentsinformation.PortShipmentsInformationPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipmentsinformation.PortShipmentsInformationSearchCriteria;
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

    PortShipmentsInformationPrintedFormQuery portShipmentsInformationPrintedFormQuery;

    public List<PortShipmentsInformationPrintedForm> getPortShipmentsInformationReport(
            @NotNull PortShipmentsInformationSearchCriteria searchCriteria) {
        return portShipmentsInformationPrintedFormQuery.perform(searchCriteria);
    }
}
