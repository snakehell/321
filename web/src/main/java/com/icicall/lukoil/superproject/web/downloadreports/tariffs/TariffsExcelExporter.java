package com.icicall.lukoil.superproject.web.downloadreports.tariffs;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffsPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;
import static com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper.getFormattedDate;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffsExcelExporter {

    private static final String TARIFFS_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/tariffsTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "tariffs";

    final PrintedFormHelper printedFormHelper;

    public void downloadReport(List<TariffsPrintedForm> printedForms,
                               LocalDate since,
                               LocalDate till) throws IOException {
        Map<String, Object> data = new HashMap<>();

        data.put("report", printedForms);

        ExcelProcessor excelProcessor = new ExcelProcessor(TARIFFS_TEMPLATE_PATH);

        excelProcessor.addPrintArea(0, printedForms.size() + 3, 8);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(since, till), true);
    }

    private String generateFileName(LocalDate since, LocalDate till) {
        DateTimeFormatter formatter = getDateFormatter(DateUtils.DatePattern.DEFAULT_WITH_DASHES);

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE,
                List.of(
                        formatter.format(since),
                        formatter.format(till),
                        getFormattedDate()
                ));
    }
}
