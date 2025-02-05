package com.icicall.lukoil.superproject.common.subsoillicences;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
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
    Integer code;
    String name;
    CounterpartyDto company;
    SubsoilLicenceStatus status;
    SubsoilLicenceType type;
    LocalDate conclusionDate;
    LocalDate startDate;
    LocalDate endDate;
    String remark;
    String series;
    String number;
    String kind;
    Boolean blocked;
    LocalDate documentEndDate;
}
