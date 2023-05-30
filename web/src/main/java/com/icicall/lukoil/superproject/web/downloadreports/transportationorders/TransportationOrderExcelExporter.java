package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderExcelExporter {
    public static final String SINGLE = "/META-INF/resources/exceltemplates/transportationOrderSingleTemplate.xlsx";
    public static final String MULTIPLE = "/META-INF/resources/exceltemplates/transportationOrderMultipleTemplate.xlsx";

    final PrintedFormHelper printedFormHelper;

    public void downloadReport(TransportationOrderPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);

        ExcelProcessor excelProcessor = new ExcelProcessor(printedForm.getTemplatePath());

        byte[] bytes = excelProcessor.process(data);

        var fileName = printedFormHelper.generateFileName(printedForm.generateFileName(),
                List.of(PrintedFormHelper.DATE_TIME_FORMATTER.format(LocalDateTime.now())));

        Faces.sendFile(bytes,
                generateFileName(printedForm),
                true);
    }

    private String generateFileName(TransportationOrderPrintedForm printedForm) {
        String fileName;
        boolean isSingle = printedForm.getItems().size() == 1;
        var dateTime = PrintedFormHelper.DATE_TIME_FORMATTER.format(LocalDateTime.now());

        if (printedForm.getIsCreation()) {
            if (isSingle) {
                var formatParameters = List.of(printedForm.getItem().getSalesOrder(), dateTime);
                fileName = "transportationOrder";
                return printedFormHelper.generateFileName(fileName, formatParameters);
            } else {
                fileName = "transportationOrderMultiple";
            }
        } else {
            if (isSingle) {
                var formatParameters = List.of(
                        printedForm.getItem().getSalesOrder(), dateTime);
                fileName = "transportationOrderCorrection";
                return printedFormHelper.generateFileName(fileName, formatParameters);
            } else {
                fileName = "transportationOrderCorrectionMultiple";
            }
        }

        return printedFormHelper.generateFileName(fileName, List.of(dateTime));
    }
}
