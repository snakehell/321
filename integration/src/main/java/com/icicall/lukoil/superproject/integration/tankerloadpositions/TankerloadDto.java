package com.icicall.lukoil.superproject.integration.tankerloadpositions;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class TankerloadDto {

    UUID id;
    String departurePointCode;
    String tankerId;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    String shipmentConditionCode;
    boolean deleted;

    List<TankerLoadPositionDto> positions;
}
