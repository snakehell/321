package com.icicall.lukoil.superproject.web.downloadreports.barrelparameters;

import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedFormType;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.MONTH_YEAR_FULL;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.MONTH_YEAR_FULL_WITH_UNDERSCORE;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedFormType.PIPE;
import static com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedFormType.PORT;
import static com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedFormType.RAILWAY;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BarrelParametersExcelExporter {
    private static final String BARREL_PARAMETERS_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/barrelParametersTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "barrelParameters";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(@NonNull BarrelParametersPrintedForm printedForm) throws IOException {
        Map<String, Object> data = createExcelDataMap(printedForm);

        ExcelProcessor excelProcessor = new ExcelProcessor(BARREL_PARAMETERS_TEMPLATE_PATH);

        addPrintArea(printedForm, excelProcessor);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(
                excelContent,
                generateFileName(printedForm.getSincePeriod(), printedForm.getTillPeriod()),
                true
        );
    }

    private Map<String, Object> createExcelDataMap(@NonNull BarrelParametersPrintedForm printedForm) {
        val monthYearFormatter = getDateFormatter(MONTH_YEAR_FULL);

        Map<String, Object> data = new HashMap<>();

        data.put("sincePeriod", monthYearFormatter.format(printedForm.getSincePeriod()));
        data.put("tillPeriod", monthYearFormatter.format(printedForm.getTillPeriod()));

        data.put("ports", printedForm.get(PORT));
        data.put("pipes", printedForm.get(PIPE));
        data.put("railways", printedForm.get(RAILWAY));

        return data;
    }

    private void addPrintArea(@NonNull BarrelParametersPrintedForm printedForm,
                              ExcelProcessor excelProcessor) {
        final int columnsCount = 5;

        Arrays.stream(BarrelParametersPrintedFormType.values())
                .forEach(barrelParametersType -> excelProcessor.addPrintArea(
                        barrelParametersType.getSheetOrder(),
                        printedForm.getPrintAreaRowsCount(barrelParametersType),
                        columnsCount
                ));
    }

    private String generateFileName(@NonNull YearMonth sinceDate, @NonNull YearMonth tillDate) {
        val monthYearFormatter = getDateFormatter(MONTH_YEAR_FULL_WITH_UNDERSCORE);

        String since = monthYearFormatter.format(sinceDate);
        String till = monthYearFormatter.format(tillDate);

        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, currentDate));
    }
}
