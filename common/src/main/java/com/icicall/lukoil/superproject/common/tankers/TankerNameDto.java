package com.icicall.lukoil.superproject.common.tankers;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerNameDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    @Builder.Default
    UUID id = UUID.randomUUID();
    String englishName;
    String name;
    LocalDate sinceDate;
    LocalDate tillDate;
    boolean activeName;
}
