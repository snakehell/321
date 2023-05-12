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
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerDto implements Serializable, Identifiable<Integer> {
    @EqualsAndHashCode.Include
    Integer id;
    Integer imo;
    Integer mmsi;
    String englishName;
    String name;
    String nameHistory;
    String status;
    String type;
    String subType;
    String subSubType;
    BigDecimal dwt;
    BigDecimal loa;
    BigDecimal beam;
    LocalDate buildDate;
    String flag;
    String hullType;
    LocalDate nameStartDate;
    LocalDate nameEndDate;
    String owner;
    BigDecimal draught;
    boolean deleted;
}
