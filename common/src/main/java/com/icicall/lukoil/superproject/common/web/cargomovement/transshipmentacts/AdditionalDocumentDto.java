package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdditionalDocumentDto implements Serializable, Identifiable<UUID> {
    @Builder.Default
    UUID id = UUID.randomUUID();
    AdditionalDocumentType type;
    String number;
    LocalDate date;
    LocalDate stampDate;
    Integer originalsNumber;
}
