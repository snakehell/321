package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class ChildDocumentDto implements DocumentInfo {
    String documentNumber;
    LocalDate documentDate;
    String vehicleNumber;
    String inventoryPositionNumber;
    ChildDocumentType childDocumentType;

    public enum ChildDocumentType {
        NEXT_ACT,
        SHORTAGE
    }

    @Override
    public String getNumber() {
        return documentNumber;
    }

    @Override
    public LocalDate getDate() {
        return documentDate;
    }
}
