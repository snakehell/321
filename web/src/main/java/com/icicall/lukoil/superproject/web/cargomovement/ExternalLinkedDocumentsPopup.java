package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedDocumentHeadersService;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.web.utils.TransshipmentActNamingHelper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExternalLinkedDocumentsPopup {

    final ExternalLinkedDocumentHeadersService service;
    final ResourceBundle applicationBundle;
    final TransshipmentActNamingHelper transshipmentActNamingHelper;

    @Getter
    String previousDocumentData;
    @Getter
    List<ExternalLinkedDocumentDataDto> items = new ArrayList<>();

    public boolean prepare(CargoMovementReportDto document) {
        TransshipmentActContent transshipmentActContent = new TransshipmentActContent() {
            @Override
            public String getNumber() {
                return document.getNumber();
            }

            @Override
            public LocalDate getDate() {
                return document.getDate();
            }
        };

        prepareData(document.getId(), transshipmentActNamingHelper.getName(transshipmentActContent));
        return true;
    }

    public boolean prepare(PlanBatchReportDto document) {
        ShippingDocumentDto shippingDocument = document.getShippingDocument();

        String shippingDocumentData = MessageFormat.format(
                applicationBundle.getString("concerningPaymentAssignmentAndRouteTelegram"),
                shippingDocument.getPaymentAssignmentNumber(),
                shippingDocument.getRouteTelegramNumber());

        prepareData(shippingDocument.getId(), shippingDocumentData);
        return true;
    }

    private void prepareData(UUID documentId, String previousDocumentNumber) {
        val receivedItems = service.getExternalLinkedDocumentsData(documentId);
        items = receivedItems.stream()
                .filter(e -> e.getDocumentNumber() != null)
                .collect(Collectors.toList());
        val documentsReceivedTime = receivedItems.stream()
                .map(ExternalLinkedDocumentDataDto::getDocumentsReceivedTimestamp)
                .max(LocalDateTime::compareTo)
                .orElseThrow(() -> new IllegalStateException("Empty documents received time"));

        previousDocumentData = formatMessage(previousDocumentNumber, documentsReceivedTime);
    }

    private String formatMessage(String number, LocalDateTime time) {
        String date = DateUtils.getDateTimeFormatter().format(time);
        return MessageFormat.format(applicationBundle.getString("numberFromDateFormat"), number, date);
    }
}
