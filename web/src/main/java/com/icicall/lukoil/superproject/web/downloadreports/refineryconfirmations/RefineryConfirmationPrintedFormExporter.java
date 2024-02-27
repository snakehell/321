package com.icicall.lukoil.superproject.web.downloadreports.refineryconfirmations;

import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RefineryConfirmationPrintedFormExporter {
    private static final String REFINERY_CONFIRMATION_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/refineryConfirmation.xlsx";
    private static final String FILE_NAME_BUNDLE = "refineryConfirmation";

    final PrintedFormHelper printedFormHelper;
    final RefineryConfirmationPrintedFormMapper mapper;

    public void downloadReport(TransportationOrderDto transportationOrder) throws IOException {
        RefineryConfirmationPrintedForm printedForm = mapper.mapToPrintedForm(transportationOrder);

        Map<String, Object> data = new HashMap<>();

        data.put("report", printedForm);

        ExcelProcessor excelProcessor = new ExcelProcessor(REFINERY_CONFIRMATION_TEMPLATE_PATH);

        excelProcessor.addPrintArea(0, 45, 3);

        byte[] excelContent = excelProcessor.process(data);

        Faces.sendFile(excelContent, generateFileName(printedForm, transportationOrder), true);
    }

    private String generateFileName(RefineryConfirmationPrintedForm printedForm,
                                    TransportationOrderDto transportationOrder) {

        String orderNumber = transportationOrder.getNumber();

        String currentDate = DateUtils.getDateFormatter(DateUtils.DatePattern.DEFAULT_WITH_DASHES)
                .format(printedForm.getCreationDate());

        List<String> params = List.of(orderNumber, currentDate);

        return printedFormHelper.generateFileName(FILE_NAME_BUNDLE, params);
    }
}
