package com.icicall.lukoil.superproject.web.downloadreports.oilquality;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.NonNull;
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
import static com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityType.ACT;
import static com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityType.AGENT;
import static com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityType.BILL_OF_LADING;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilQualityExcelExporter {
    private static final String OIL_QUALITY_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/oilQualityTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "oilQuality";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(OilQualityPrintedForm printedForm) throws IOException {
        Map<String, Object> data = createExcelDataMap(printedForm);

        ExcelProcessor excelProcessor = new ExcelProcessor(OIL_QUALITY_TEMPLATE_PATH);

        addPrintArea(printedForm, excelProcessor);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(
                excelContent,
                generateFileName(printedForm.getSincePeriod(), printedForm.getTillPeriod()),
                true
        );
    }

    private Map<String, Object> createExcelDataMap(@NonNull OilQualityPrintedForm printedForm) {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR_FULL);
        var actsMap = printedForm.getActsMap();

        Map<String, Object> data = new HashMap<>();

        data.put("sincePeriod", monthYearFormatter.format(printedForm.getSincePeriod()));
        data.put("tillPeriod", monthYearFormatter.format(printedForm.getTillPeriod()));

        data.put("billOfLadings", actsMap.get(BILL_OF_LADING));
        data.put("acts", actsMap.get(ACT));
        data.put("agents", actsMap.get(AGENT));

        return data;
    }

    private void addPrintArea(@NonNull OilQualityPrintedForm printedForm,
                              ExcelProcessor excelProcessor) {
        excelProcessor.addPrintArea(
                BILL_OF_LADING.getSheetOrder(),
                printedForm.getPrintAreaRowsCount(BILL_OF_LADING),
                BILL_OF_LADING.getColumnsCount()
        );
        excelProcessor.addPrintArea(
                ACT.getSheetOrder(),
                printedForm.getPrintAreaRowsCount(ACT),
                ACT.getColumnsCount()
        );
        excelProcessor.addPrintArea(
                AGENT.getSheetOrder(),
                printedForm.getPrintAreaRowsCount(AGENT),
                AGENT.getColumnsCount()
        );
    }

    private String generateFileName(@NonNull YearMonth sinceDate, @NonNull YearMonth tillDate) {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR_FULL_WITH_UNDERSCORE);

        String since = monthYearFormatter.format(sinceDate);
        String till = monthYearFormatter.format(tillDate);

        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, currentDate));
    }
}
