package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class ChildDocumentDto {
    String documentNumber;
    LocalDate documentDate;
    String vehicleNumber;
    String inventoryPositionNumber;
    ChildDocumentType childDocumentType;

    public enum ChildDocumentType {
        NEXT_ACT,
        SHORTAGE
    }
}
