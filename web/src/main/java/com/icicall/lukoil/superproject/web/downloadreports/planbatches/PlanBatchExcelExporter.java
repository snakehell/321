package com.icicall.lukoil.superproject.web.downloadreports.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.utils.ConsigneeNamingHelper;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.InstructionPositionNamingHelper;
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
import java.util.Locale;
import java.util.Map;

import static com.icicall.lukoil.superproject.web.utils.FormatUtils.getLocalizedIntervalYearMonth;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchExcelExporter {
    private static final String PLAN_BATCH_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/planBatchesTemplate.xlsx";
    private static final String PLAN_BATCH_CUSTOMIZABLE_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/planBatchesCustomizableTemplate.xlsx";

    private static final String PLAN_BATCH_CUSTOMIZABLE_REPORT_TEMPLATE = "planBatchCustomizableDataRegisterReport";
    private static final String PLAN_BATCH_REPORT_TEMPLATE = "planBatchExtendedDataRegisterReport";

    PrintedFormHelper printedFormHelper;
    EnumsNamingHelper enumsNamingHelper;
    InstructionPositionNamingHelper instructionPositionNamingHelper;
    ConsigneeNamingHelper consigneeNamingHelper;

    public void downloadReport(List<PlanBatchPrintedForm> report, List<YearMonth> shippingPeriod) throws IOException {
        Map<String, Object> data = new HashMap<>();

        data.put("report", report);
        data.put("enumsNamingHelper", enumsNamingHelper);
        data.put("instructionPositionNamingHelper", instructionPositionNamingHelper);
        data.put("consigneeNamingHelper", consigneeNamingHelper);

        ExcelProcessor excelProcessor = new ExcelProcessor(PLAN_BATCH_TEMPLATE_PATH);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(shippingPeriod, PLAN_BATCH_REPORT_TEMPLATE), true);
    }

    public void downloadCustomizableReport(List<PlanBatchPrintedForm> report,
                                           List<YearMonth> shippingPeriod,
                                           List<Integer> excludedColumns) throws IOException {

        Map<String, Object> data = new HashMap<>();

        data.put("report", report);
        data.put("enumsNamingHelper", enumsNamingHelper);
        data.put("instructionPositionNamingHelper", instructionPositionNamingHelper);
        data.put("consigneeNamingHelper", consigneeNamingHelper);
        data.put("excludedColumnIndexes", excludedColumns);

        ExcelProcessor excelProcessor = new ExcelProcessor(PLAN_BATCH_CUSTOMIZABLE_TEMPLATE_PATH);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(shippingPeriod, PLAN_BATCH_CUSTOMIZABLE_REPORT_TEMPLATE), true);
    }

    private String generateFileName(List<YearMonth> shippingPeriod, String fileNameTemplate) {
        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        String shippingDate;
        Locale locale = new Locale("ru");

        if (shippingPeriod.size() < 2) {
            shippingDate = FormatUtils.getLocalizedYearMonth(shippingPeriod.get(0), locale);
        } else {
            shippingDate = getLocalizedIntervalYearMonth(shippingPeriod.get(0), shippingPeriod.get(1), locale);
        }

        return printedFormHelper.generateFileName(fileNameTemplate, List.of(shippingDate, currentDate));
    }
}
