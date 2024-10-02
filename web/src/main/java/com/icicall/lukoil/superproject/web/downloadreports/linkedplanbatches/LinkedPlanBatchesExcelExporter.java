package com.icicall.lukoil.superproject.web.downloadreports.linkedplanbatches;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches.LinkedPlanBatchesPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.MONTH_YEAR;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LinkedPlanBatchesExcelExporter {

    private static final String LINKED_PLAN_BATCHES_TEMPLATE =
            "/META-INF/resources/exceltemplates/linkedPlanBatchesTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "linkedPlanBatches";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(LinkedPlanBatchesPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);

        ExcelProcessor excelProcessor = new ExcelProcessor(LINKED_PLAN_BATCHES_TEMPLATE);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(printedForm), true);
    }

    private String generateFileName(LinkedPlanBatchesPrintedForm printedForm) {
        DateTimeFormatter dateDashFormatter = DateUtils.getDateFormatter(MONTH_YEAR);
        String since = dateDashFormatter.format(printedForm.getSince());
        String till = dateDashFormatter.format(printedForm.getTill());
        String current = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, current));
    }
}
