package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExternalLinkedDocumentsPopup {

    final TransshipmentActService service;

    @Getter
    List<ExternalLinkedDocumentDataDto> items = new ArrayList<>();

    @Getter
    LocalDate documentDate;

    @Getter
    String documentNumber;

    public boolean prepare(CargoMovementReportDto document) {
        documentDate = document.getDate();
        documentNumber = document.getNumber();
        items = service.getExternalLinkedDocumentsData(document.getId());
        return true;
    }
}
