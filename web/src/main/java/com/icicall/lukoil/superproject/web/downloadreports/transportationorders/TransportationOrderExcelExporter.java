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
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderExcelExporter {
    private static final String SINGLE = "/META-INF/resources/exceltemplates/transportationOrderTemplate.xlsx";
    private static final String MULTIPLE = "/META-INF/resources/exceltemplates/transportationOrdersTemplate.xlsx";

    final PrintedFormHelper printedFormHelper;

    public void downloadReport(TransportationOrderPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);

        ExcelProcessor excelProcessor = new ExcelProcessor(getTemplatePath(printedForm));

        byte[] bytes = excelProcessor.process(data);

        Faces.sendFile(bytes,
                generateFileName(printedForm),
                true);
    }

    private String getTemplatePath(TransportationOrderPrintedForm printedForm) {
        return printedForm.getItems().size() == 1
                ? SINGLE
                : MULTIPLE;
    }

    private String generateFileName(TransportationOrderPrintedForm printedForm) {
        String fileName;
        boolean isSingle = printedForm.getItems().size() == 1;

        if (printedForm.getIsCreation()) {
            fileName = isSingle
                    ? "transportationOrder"
                    : "transportationOrderMultiple";
        } else {
            fileName = isSingle
                    ? "transportationOrderCorrection"
                    : "transportationOrderCorrectionMultiple";
        }

        return printedFormHelper.generateFileName(fileName,
                List.of(PrintedFormHelper.DATE_FORMATTER.format(LocalDate.now())));
    }
}
