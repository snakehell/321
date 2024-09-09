package com.icicall.lukoil.superproject.web.downloadreports.planbatches.pipeoilsupplies;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import com.icicall.lukoil.superproject.web.utils.TransportationOrderNamingHelper;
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
public class PipeOilSuppliesExcelExporter {

    private static final String PIPE_OIL_SUPPLIES_TEMPLATE =
            "/META-INF/resources/exceltemplates/pipeOilSuppliesTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "pipeOilSupplies";

    PrintedFormHelper printedFormHelper;
    EnumsNamingHelper enumsNamingHelper;
    TransportationOrderNamingHelper transportationOrderNamingHelper;

    public void downloadReport(PipeOilSuppliesPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("enumsNamingHelper", enumsNamingHelper);
        data.put("transportationOrderNamingHelper", transportationOrderNamingHelper);

        ExcelProcessor excelProcessor = new ExcelProcessor(PIPE_OIL_SUPPLIES_TEMPLATE);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(printedForm), true);
    }

    private String generateFileName(PipeOilSuppliesPrintedForm printedForm) {
        DateTimeFormatter dateDashFormatter = DateUtils.getDateFormatter(MONTH_YEAR);
        String since = dateDashFormatter.format(printedForm.getSince());
        String till = dateDashFormatter.format(printedForm.getTill());
        String current = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, current));
    }
}
