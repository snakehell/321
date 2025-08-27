package com.icicall.lukoil.superproject.web.downloadreports.refineryshipmentsbalance;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalancePrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance.RefineryShipmentsBalanceSearchCriteria;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT_WITH_DASHES;
import static com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper.getFormattedDate;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RefineryShipmentsBalanceExcelExporter {
    private static final String REFINERY_SHIPMENTS_BALANCE_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/refineryShipmentsBalanceTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "refineryShipmentsBalance";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(RefineryShipmentsBalancePrintedForm printedForm,
                               RefineryShipmentsBalanceSearchCriteria searchCriteria) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);

        ExcelProcessor excelProcessor = new ExcelProcessor(REFINERY_SHIPMENTS_BALANCE_TEMPLATE_PATH);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(searchCriteria), true);
    }

    private String generateFileName(RefineryShipmentsBalanceSearchCriteria searchCriteria) {
        DateTimeFormatter dateDashFormatter = DateUtils.getDateFormatter(DEFAULT_WITH_DASHES);
        String since = dateDashFormatter.format(searchCriteria.getSinceDate());
        String till = dateDashFormatter.format(searchCriteria.getTillDate());
        String balanceDate = dateDashFormatter.format(searchCriteria.getBalanceDate());
        String current = getFormattedDate();

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, balanceDate, current));
    }
}
