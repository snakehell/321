package com.icicall.lukoil.superproject.common.subsoillicences;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.LicenceStatus;
import com.icicall.lukoil.superproject.common.web.enums.SubsoilLicenceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SubsoilLicenceDto implements Serializable, Identifiable<UUID>, SubsoilLicenceContent {
    @EqualsAndHashCode.Include
    UUID id;
    Integer externalId;
    Integer code;
    CounterpartyDto rightHolder;
    Integer historicalRightHolderCode;
    Integer number;
    String series;
    SubsoilLicenceType type;
    String tractLicenceName;
    LocalDate startDate;
    LocalDate endDate;
    LocalDate additionEndDate;
    LicenceStatus status;
}
