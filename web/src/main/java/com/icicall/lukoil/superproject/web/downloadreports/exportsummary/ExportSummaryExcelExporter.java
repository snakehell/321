package com.icicall.lukoil.superproject.web.downloadreports.exportsummary;

import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummaryPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary.ExportSummarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExportSummaryExcelExporter {

    private static final String EXPORT_SUMMARY_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/exportSummaryTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "exportSummary";

    PrintedFormHelper printedFormHelper;
    EnumsNamingHelper enumsNamingHelper;

    public void downloadReport(ExportSummaryPrintedForm printedForm,
                               ExportSummarySearchCriteria searchCriteria) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("enumsNamingHelper", enumsNamingHelper);
        ExcelProcessor excelProcessor = new ExcelProcessor(EXPORT_SUMMARY_TEMPLATE_PATH);
        String sheetName = generateSheetName(searchCriteria.getMonth());
        excelProcessor.addSheetName(sheetName);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(searchCriteria.getMonth()), true);
    }

    private String generateFileName(YearMonth period) {
        String month = convertToNominativeCase(period, "_");
        String current = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(month, current));
    }

    private String generateSheetName(YearMonth period) {
        String month = convertToNominativeCase(period);

        return month != null
                ? StringUtils.capitalize(month)
                : null;
    }
}
