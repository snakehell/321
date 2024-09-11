package com.icicall.lukoil.superproject.web.downloadreports.fullregistershipmentsdata;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata.FullRegisterShipmentsPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FullRegisterShipmentsDataExcelExporter {
    private static final String FULL_REGISTER_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/fullRegisterShipmentsDataExcelTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "fullRegisterShipmentsData";

    EnumsNamingHelper enumsNamingHelper;

    PrintedFormHelper printedFormHelper;

    public void downloadReport(FullRegisterShipmentsPrintedForm report) throws IOException {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR_FULL);

        Map<String, Object> data = new HashMap<>();

        data.put("report", report);
        data.put("monthYearFormatter", monthYearFormatter);
        data.put("enumsNamingHelper", enumsNamingHelper);

        ExcelProcessor excelProcessor = new ExcelProcessor(FULL_REGISTER_TEMPLATE_PATH);

        excelProcessor.addPrintArea(0, report.getData().size(), 26);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(report), true);
    }

    private String generateFileName(FullRegisterShipmentsPrintedForm report) {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR);

        String since = monthYearFormatter.format(report.getSinceDate());
        String till = monthYearFormatter.format(report.getTillDate());

        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, currentDate));
    }
}
