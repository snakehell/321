package com.icicall.lukoil.superproject.common.tankers;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerDto {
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
