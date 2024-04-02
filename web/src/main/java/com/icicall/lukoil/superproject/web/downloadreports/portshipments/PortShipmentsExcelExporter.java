package com.icicall.lukoil.superproject.web.downloadreports.portshipments;

import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.portshipments.PortShipmentsPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PortShipmentsExcelExporter {
    private static final String PORT_SHIPMENTS_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/portShipmentsTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "portShipments";

    PrintedFormHelper printedFormHelper;
    EnumsNamingHelper enumsNamingHelper;

    public void downloadReport(List<PortShipmentsPrintedForm> printedForm,
                               YearMonth since,
                               YearMonth till) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("enumsNamingHelper", enumsNamingHelper);
        ExcelProcessor excelProcessor = new ExcelProcessor(PORT_SHIPMENTS_TEMPLATE_PATH);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(since, till), true);
    }

    private String generateFileName(YearMonth sinceDate, YearMonth tillDate) {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR);

        String since = monthYearFormatter.format(sinceDate);
        String till = monthYearFormatter.format(tillDate);
        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, currentDate));
    }
}
