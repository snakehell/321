package com.icicall.lukoil.superproject.integration.tankerloadpositions;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class TankerloadDto {

    UUID id;
    Instant creationTimestamp;
    Instant lastCreationTimeStamp;
    String departurePointCode;
    String tankerId;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    boolean deleted;

    List<TankerLoadPositionDto> positions;
}
