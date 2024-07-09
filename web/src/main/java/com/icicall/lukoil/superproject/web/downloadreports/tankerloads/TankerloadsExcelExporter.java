package com.icicall.lukoil.superproject.web.downloadreports.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.utils.EnumsNamingHelper;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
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

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerloadsExcelExporter {
    private static final String TANKERLOADS_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/tankerloadsTemplate.xlsx";

    private static final String FILE_NAME_BUNDLE = "tankerloadsReport";

    final PrintedFormHelper printedFormHelper;
    final EnumsNamingHelper enumsNamingHelper;

    public void downloadReport(List<TankerloadPrintedForm> report, YearMonth shippingPeriod) throws IOException {
        Map<String, Object> data = new HashMap<>();

        data.put("report", report);
        data.put("enumsNamingHelper", enumsNamingHelper);

        ExcelProcessor excelProcessor = new ExcelProcessor(TANKERLOADS_TEMPLATE_PATH);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(shippingPeriod), true);
    }

    private String generateFileName(YearMonth shippingPeriod) {
        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());
        Locale locale = new Locale("ru");
        String shippingDate = FormatUtils.getLocalizedYearMonth(shippingPeriod, locale);

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(shippingDate, currentDate));
    }
}
