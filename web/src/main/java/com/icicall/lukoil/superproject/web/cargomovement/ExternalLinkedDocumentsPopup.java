package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedDocumentHeadersService;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.web.utils.DocumentInfoNamingHelper;
import com.icicall.lukoil.superproject.web.utils.TransshipmentActNamingHelper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.WHITESPACE;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExternalLinkedDocumentsPopup {

    final ExternalLinkedDocumentHeadersService service;
    final ResourceBundle applicationBundle;
    final TransshipmentActNamingHelper transshipmentActNamingHelper;
    final DocumentInfoNamingHelper documentInfoNamingHelper;

    @Getter
    String header;
    @Getter
    List<ExternalLinkedDocumentDataDto> items = new ArrayList<>();

    public boolean prepare(CargoMovementReportDto document) {
        prepareData(document.getId(),
                    transshipmentActNamingHelper.getName(document),
                    applicationBundle.getString("primaryDocumentDative"));
        return true;
    }

    public boolean prepare(PlanBatchReportDto document) {
        ShippingDocumentDto shippingDocument = document.getShippingDocument();

        String shippingDocumentData = MessageFormat.format(
                applicationBundle.getString("concerningPaymentAssignmentAndRouteTelegram"),
                shippingDocument.getPaymentAssignmentNumber(),
                shippingDocument.getRouteTelegramNumber());

        prepareData(shippingDocument.getId(), shippingDocumentData, applicationBundle.getString("freightCostsDative"));
        return true;
    }

    public boolean prepare(InventoryReportDto document) {
        prepareData(document.getId(),
                    documentInfoNamingHelper.getName(document),
                    applicationBundle.getString("inventoryActDative"));
        return true;
    }

    private void prepareData(UUID documentId, String previousDocumentNumber, String documentName) {
        val receivedItems = service.getExternalLinkedDocumentsData(documentId);
        items = receivedItems.stream()
                .filter(e -> e.getDocumentNumber() != null)
                .collect(Collectors.toList());
        val documentsReceivedTime = receivedItems.stream()
                .map(ExternalLinkedDocumentDataDto::getDocumentsReceivedTimestamp)
                .max(LocalDateTime::compareTo)
                .orElseThrow(() -> new IllegalStateException("Empty documents received time"));

        buildHeader(documentName + WHITESPACE + previousDocumentNumber, documentsReceivedTime);
    }

    private void buildHeader(String number,
                             LocalDateTime documentsReceivedTime) {

        header = String.format("%s %s %s",
                applicationBundle.getString("lukoilExternalLinkedDocuments"),
                applicationBundle.getString("to"),
                buildDocumentInfo(number, documentsReceivedTime));
    }

    private String buildDocumentInfo(String number, LocalDateTime documentsReceivedTime) {
        return MessageFormat.format(applicationBundle.getString("numberFromDateFormat"),
                number,
                DateUtils.getDateTimeFormatter().format(documentsReceivedTime));
    }
}
