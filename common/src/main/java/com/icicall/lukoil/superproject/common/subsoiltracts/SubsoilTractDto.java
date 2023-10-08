package com.icicall.lukoil.superproject.common.subsoiltracts;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SubsoilTractDto implements Serializable, Identifiable<UUID>, SubsoilTractContent {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    Integer code;
    List<SubsoilLicenceDto> subsoilLicences;
}
