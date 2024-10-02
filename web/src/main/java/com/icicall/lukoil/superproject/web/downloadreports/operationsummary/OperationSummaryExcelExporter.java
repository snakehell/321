package com.icicall.lukoil.superproject.web.downloadreports.operationsummary;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary.OperationSummaryPrintedForm;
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
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OperationSummaryExcelExporter {
    private static final String OPERATION_SUMMARY_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/operationSummaryTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "operationSummary";

    PrintedFormHelper printedFormHelper;

    EnumsNamingHelper enumsNamingHelper;

    public void downloadReport(OperationSummaryPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("enumsNamingHelper", enumsNamingHelper);

        ExcelProcessor excelProcessor = new ExcelProcessor(OPERATION_SUMMARY_TEMPLATE_PATH);
        excelProcessor.addPrintArea(0, printedForm.getRowsCount(), printedForm.getColumnsCount());
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(printedForm.getMonth()), true);
    }

    private String generateFileName(YearMonth month) {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR);

        String yearMonth = monthYearFormatter.format(month);
        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(yearMonth, currentDate));
    }
}
