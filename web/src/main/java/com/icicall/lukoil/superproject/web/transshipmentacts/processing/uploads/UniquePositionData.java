package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
class UniquePositionData {
    LocalDate drainTillDate;
    LocalDate drainActDate;
    String waybillNumber;
    String vehicleNumber;
    String containerNumber;
    UUID materialTechnicalResourceId;
    String customsCargoDeclaration;
    UUID previousActId;
}
