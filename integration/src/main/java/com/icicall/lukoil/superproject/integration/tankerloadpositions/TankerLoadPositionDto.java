package com.icicall.lukoil.superproject.integration.tankerloadpositions;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class TankerLoadPositionDto {

    UUID id;
    String materialCode;
    BigDecimal netVolume;
}
