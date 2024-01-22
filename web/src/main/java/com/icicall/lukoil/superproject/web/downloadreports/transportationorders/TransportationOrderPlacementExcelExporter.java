package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.export.excel.ExcelProcessor;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementHolder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.data.util.Pair;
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
    private static final String MULTIPLE_CREATION_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/transportationOrderMultipleCreationTemplate.xlsx";
    private static final String MULTIPLE_CORRECTION_TEMPLATE_PATH =
            "/META-INF/resources/exceltemplates/transportationOrderMultipleCorrectionTemplate.xlsx";

    final User currentUser;
    final PrintedFormHelper printedFormHelper;
    final TransportationOrderService transportationOrderService;

    public void downloadReport(TransportationOrderPlacementHolder placementHolder) throws IOException {
        TransportationOrderPrintedForm printedForm = placementHolder.getPrintedForm();

        Map<String, Object> data = new HashMap<>();
        data.put("report", printedForm);
        data.put("dateFormatter", DateUtils.getDateFormatter());

        ExcelProcessor excelProcessor = new ExcelProcessor(getTemplatePath(printedForm));
        Pair<Integer, Integer> printAreaSetting = getPrintAreaRangeSettings(printedForm);

        final int rowsCount = printAreaSetting.getFirst();
        final int columnsCount = printAreaSetting.getSecond();

        excelProcessor.addPrintArea(0, rowsCount, columnsCount);
        byte[] excelContent = excelProcessor.process(data);

        if (!placementHolder.isDraft()) {
            transportationOrderService.importPlacedTransportationOrders(
                    placementHolder.getTransportationOrders(), buildUploadDocument(placementHolder, excelContent));
        }

        Faces.sendFile(excelContent, getFilename(placementHolder), true);
    }

    private String getTemplatePath(TransportationOrderPrintedForm printedForm) {
        return printedForm.isSingle()
                ? getSingleTemplatePath(printedForm)
                : getMultipleTemplatePath(printedForm);
    }

    private String getSingleTemplatePath(TransportationOrderPrintedForm printedForm) {
        return printedForm.getCargoType() == CargoType.OIL
                ? SINGLE_OIL_TEMPLATE_PATH
                : SINGLE_OIL_PRODUCT_TEMPLATE_PATH;
    }

    private String getMultipleTemplatePath(TransportationOrderPrintedForm printedForm) {
        return printedForm.isCreation()
                ? MULTIPLE_CREATION_TEMPLATE_PATH
                : MULTIPLE_CORRECTION_TEMPLATE_PATH;
    }

    private String getFilename(TransportationOrderPlacementHolder placementHolder) {
        TransportationOrderPrintedForm printedForm = placementHolder.getPrintedForm();
        String fileName;

        var orderType = placementHolder.getTransportationOrders()
                .stream()
                .map(TransportationOrderDto::getTransportationOrderType)
                .findAny()
                .orElseThrow(() -> new IllegalStateException("Empty transportation orders"));

        if (placementHolder.isDraft()) {
            fileName = orderType == TransportationOrderType.SINGLE
                    ? "transportationOrderDraft"
                    : "transportationOrderMultipleDraft";
            return printedFormHelper.generateFileName(fileName, getParametersForFilename(placementHolder, orderType));
        }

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

        return printedFormHelper.generateFileName(fileName, getParametersForFilename(placementHolder, orderType));
    }

    private List<String> getParametersForFilename(TransportationOrderPlacementHolder placementHolder,
                                                  TransportationOrderType orderType) {
        TransportationOrderPrintedForm printedForm = placementHolder.getPrintedForm();
        var formattedDate = PrintedFormHelper.getDateTimeFormatter().format(LocalDateTime.now());

        if (placementHolder.isDraft()) {
            return orderType == TransportationOrderType.SINGLE
                    ? List.of(printedForm.getHeaderInfo().getPlanBatchNumber(), formattedDate)
                    : List.of(formattedDate);
        }

        return printedForm.isSingle()
                ? List.of(printedForm.getItem().getSalesOrder(), formattedDate)
                : List.of(formattedDate);
    }

    private UploadDocumentDto buildUploadDocument(TransportationOrderPlacementHolder placementHolder,
                                                  byte[] excelContent) {
        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(UUID.randomUUID())
                .fileName(getFilename(placementHolder))
                .contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .state(UploadDocumentState.CREATED)
                .username(currentUser.getUsername())
                .build();

        return UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(excelContent)
                .build();
    }

    private Pair<Integer, Integer> getPrintAreaRangeSettings(TransportationOrderPrintedForm printedForm) {
        return printedForm.isSingle()
                ? Pair.of(printedForm.getSingleTemplateDefaultRows(), printedForm.getSingleTemplateDefaultCols())
                : getPrintAreaRangeSettingsForMultipleOrder(printedForm);
    }

    private Pair<Integer, Integer> getPrintAreaRangeSettingsForMultipleOrder(
            TransportationOrderPrintedForm printedForm) {
        return printedForm.isCreation()
                ? Pair.of(
                printedForm.getMultipleTemplateDefaultRows() + printedForm.getItems().size(),
                printedForm.getMultipleTemplateCreationDefaultCols())
                : Pair.of(
                printedForm.getMultipleTemplateDefaultRows() + printedForm.getItems().size(),
                printedForm.getMultipleTemplateCorrectionDefaultCols());
    }
}
