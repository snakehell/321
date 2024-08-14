package com.icicall.lukoil.superproject.web.downloadreports.briefregistershipmentdata;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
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
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.MONTH_YEAR_WITH_DOT;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BriefRegisterShipmentDataExcelExporter {
    private static final String BRIEF_REGISTER_SHIPMENT_DATA_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/briefRegisterShipmentDataTemplate.xlsx";
    private static final String FILE_NAME_BUNDLE = "briefRegisterShipmentData";

    PrintedFormHelper printedFormHelper;

    public void downloadReport(BriefRegisterShipmentDataPrintedForm briefRegisterShipmentDataPrintedForm,
                               YearMonth since,
                               YearMonth till) throws IOException {
        DateTimeFormatter dateTimeFormatter = DateUtils.getDateFormatter(MONTH_YEAR_WITH_DOT);
        Map<String, Object> data = new HashMap<>();
        data.put("report", briefRegisterShipmentDataPrintedForm);
        data.put("since", dateTimeFormatter.format(since));
        data.put("till", dateTimeFormatter.format(till));

        ExcelProcessor excelProcessor = new ExcelProcessor(BRIEF_REGISTER_SHIPMENT_DATA_TEMPLATE_PATH);
        byte[] excelContent = excelProcessor.process(data);
        Faces.sendFile(excelContent, generateFileName(since, till), true);
    }

    private String generateFileName(YearMonth sinceDate, YearMonth tillDate) {
        val monthYearFormatter = getDateFormatter(DateUtils.DatePattern.MONTH_YEAR);

        String since = monthYearFormatter.format(sinceDate);
        String till = monthYearFormatter.format(tillDate);
        String currentDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, List.of(since, till, currentDate));
    }
}
