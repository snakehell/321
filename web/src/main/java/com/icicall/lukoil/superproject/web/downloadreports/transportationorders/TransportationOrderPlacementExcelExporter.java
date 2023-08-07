package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.domain.docs.UploadDocument;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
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
import java.util.UUID;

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
    final TransportationOrderService transportationOrderService;

    public void downloadReport(TransportationOrderPlacementHolder placementHolder) throws IOException {
        TransportationOrderPrintedForm printedForm = placementHolder.getPrintedForm();

        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("dateFormatter", DateUtils.getDateFormatter());

        ExcelProcessor excelProcessor = new ExcelProcessor(getTemplatePath(printedForm));

        byte[] excelContent = excelProcessor.process(data);

        transportationOrderService.importPlacedTransportationOrders(
                placementHolder.getTransportationOrders(), buildUploadDocument(printedForm, excelContent));

        Faces.sendFile(excelContent, getFilename(printedForm), true);
    }

    public void downloadHistoryReport(UploadDocument uploadDocument) throws IOException {
        var header = uploadDocument.getHeader();
        Faces.sendFile(uploadDocument.getContent(), header.getFileName(), true);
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

    private String getFilename(TransportationOrderPrintedForm printedForm) {
        String fileName;

        boolean isCreation = printedForm.isCreation();
        boolean isSingle = printedForm.isSingle();

        if (isCreation) {
            fileName = isSingle
                    ? "transportationOrder"
                    : "transportationOrderMultiple";
        } else {
            fileName = isSingle
                    ? "transportationOrderCorrection"
                    : "transportationOrderCorrectionMultiple";
        }

        return printedFormHelper.generateFileName(fileName, getParametersForFilename(printedForm));
    }

    private List<String> getParametersForFilename(TransportationOrderPrintedForm printedForm) {
        var formattedDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        return printedForm.isSingle()
                ? List.of(printedForm.getItem().getSalesOrder(), formattedDate)
                : List.of(formattedDate);
    }

    private UploadDocumentDto buildUploadDocument(TransportationOrderPrintedForm printedForm, byte[] excelContent) {
        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(UUID.randomUUID())
                .fileName(getFilename(printedForm))
                .contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .state(UploadDocumentState.CREATED)
                .username(currentUser.getUsername())
                .build();

        return UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(excelContent)
                .build();
    }
}
