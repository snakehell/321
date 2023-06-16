package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderPlacementExcelExporter {
    public static final String SINGLE = "/META-INF/resources/exceltemplates/transportationOrderSingleTemplate.xlsx";
    public static final String MULTIPLE = "/META-INF/resources/exceltemplates/transportationOrderMultipleTemplate.xlsx";

    final PrintedFormHelper printedFormHelper;

    public void downloadReport(TransportationOrderPrintedForm printedForm) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("dateFormatter", DateUtils.getDateFormatter());

        ExcelProcessor excelProcessor = new ExcelProcessor(printedForm.getTemplatePath());

        byte[] bytes = excelProcessor.process(data);

        var fileName = printedFormHelper.generateFileName(
                printedForm.getFilename(),
                printedForm.getParametersForFilename()
        );

        Faces.sendFile(bytes, fileName, true);
    }
}
