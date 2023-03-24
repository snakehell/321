package com.icicall.lukoil.superproject.common.web.uoms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UomDto implements Serializable {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
}
