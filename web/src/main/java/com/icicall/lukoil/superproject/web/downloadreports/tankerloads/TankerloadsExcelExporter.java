package com.icicall.lukoil.superproject.web.downloadreports.tankerloads;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.tankerloads.TankerloadPrintedForm;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import processor.ExcelProcessor;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper.getFormattedDate;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadsExcelExporter {
    private static final String TANKERLOADS_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/tankerloadsTemplate.xlsx";

    private static final String FILE_NAME_BUNDLE = "tankerloadsReport";

    PrintedFormHelper printedFormHelper;
    LocaleController localeController;
    ResourceBundle tankerloadsBundle;

    public void downloadReport(List<TankerloadPrintedForm> report, List<YearMonth> shippingDates) throws IOException {
        Map<String, Object> data = new HashMap<>();

        data.put("report", report);
        data.put("tankerloadsBundle", tankerloadsBundle);

        ExcelProcessor excelProcessor = new ExcelProcessor(TANKERLOADS_TEMPLATE_PATH);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(shippingDates), true);
    }

    private String generateFileName(List<YearMonth> shippingDates) {
        String shippingDate;
        Locale locale = localeController.getLocale();

        if (shippingDates.size() < 2) {
            shippingDate = printedFormHelper.getLocalizedYearMonth(shippingDates.get(0), locale);
        } else {
            shippingDate = printedFormHelper.getLocalizedIntervalYearMonth(shippingDates.get(0), shippingDates.get(1),
                    locale);
        }

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(shippingDate, getFormattedDate()));
    }
}
