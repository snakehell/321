package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
//TODO: dummy, modify when the entity for the license areas is added
public class PlanBatchLicenseAreaDto implements Serializable, Identifiable<UUID> {
    UUID id;
    String licenseArea;
    BigDecimal volume;
}
