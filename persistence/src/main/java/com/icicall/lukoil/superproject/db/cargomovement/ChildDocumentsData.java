package com.icicall.lukoil.superproject.db.cargomovement;

import lombok.Value;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Value
@FieldNameConstants
public class ChildDocumentsData implements Serializable {
    UUID id;
    String date;
    String number;
    String vehicleNumber;
    String inventoryPositionNumber;
    String type;

    public LocalDate getDate() {
        return LocalDate.parse(date);
    }
}
