package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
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
    TransshipmentActContent transshipmentActContent;
    @Getter
    List<ExternalLinkedDocumentDataDto> items = new ArrayList<>();

    public boolean prepare(CargoMovementReportDto document) {
        transshipmentActContent = new TransshipmentActContent() {
            @Override
            public String getNumber() {
                return document.getNumber();
            }

            @Override
            public LocalDate getDate() {
                return document.getDate();
            }
        };
        items = service.getExternalLinkedDocumentsData(document.getId());
        return true;
    }
}
