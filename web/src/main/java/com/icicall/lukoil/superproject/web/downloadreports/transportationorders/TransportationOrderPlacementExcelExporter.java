package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.transportationorders.TransportationOrderDocumentSaver;
import com.icicall.lukoil.superproject.web.transportationorders.TransportationOrderDocumentSaverHolder;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementHolder;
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
public class TransportationOrderPlacementExcelExporter {
    private static final String SINGLE_OIL_PRODUCT_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/transportationOrderOilProductTemplate.xlsx";
    private static final String SINGLE_OIL_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/transportationOrderOilTemplate.xlsx";
    private static final String MULTIPLE_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/transportationOrderMultipleTemplate.xlsx";

    final User currentUser;
    final PrintedFormHelper printedFormHelper;
    final TransportationOrderDocumentSaver documentSaver;

    public void downloadReport(TransportationOrderPlacementHolder placementHolder) throws IOException {
        TransportationOrderPrintedForm printedForm = placementHolder.getPrintedForm();

        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("dateFormatter", DateUtils.getDateFormatter());

        ExcelProcessor excelProcessor = new ExcelProcessor(getTemplatePath(printedForm));

        byte[] excelContent = excelProcessor.process(data);

        var fileName = printedFormHelper.generateFileName(
                getFilename(printedForm.isCreation(), printedForm.isSingle()),
                getParametersForFilename(printedForm)
        );

        TransportationOrderDocumentSaverHolder documentSaverHolder = new TransportationOrderDocumentSaverHolder(
                fileName,
                currentUser.getUsername(),
                placementHolder.getTransportationOrders(),
                excelContent);

        documentSaver.importPlacedTransportationOrders(documentSaverHolder);

        Faces.sendFile(excelContent, fileName, true);
    }

    private String getTemplatePath(TransportationOrderPrintedForm printedForm) {
        return printedForm.isSingle()
                ? getSingleTemplatePath(printedForm)
                : MULTIPLE_TEMPLATE_PATH;
    }

    private String getSingleTemplatePath(TransportationOrderPrintedForm printedForm) {
        return printedForm.getCargoType() == CargoType.OIL
                ? SINGLE_OIL_TEMPLATE_PATH
                : SINGLE_OIL_PRODUCT_TEMPLATE_PATH;
    }

    private String getFilename(boolean isCreation, boolean isSingle) {
        String fileName;

        if (isCreation) {
            fileName = isSingle
                    ? "transportationOrder"
                    : "transportationOrderMultiple";
        } else {
            fileName = isSingle
                    ? "transportationOrderCorrection"
                    : "transportationOrderCorrectionMultiple";
        }

        return fileName;
    }

    private List<String> getParametersForFilename(TransportationOrderPrintedForm printedForm) {
        var formattedDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedForm.isSingle()
                ? List.of(printedForm.getItem().getSalesOrder(), formattedDate)
                : List.of(formattedDate);
    }
}
