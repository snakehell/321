package com.icicall.lukoil.superproject.common.tankers;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerDto implements Serializable, Identifiable<Integer>, ExportEntity {
    @EqualsAndHashCode.Include
    Integer id;
    Instant lastChangeTimestamp;
    Instant integrationVersion;
    Integer imo;
    Integer mmsi;
    String englishName;
    String name;
    String nameHistory;
    String status;
    TankerTypeDto type;
    TankerSubTypeDto subType;
    TankerSubSubTypeDto subSubType;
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
    boolean draft;

    List<TankerNameDto> tankerNames = new ArrayList<>();

    @Override
    public String getEntityId() {
        return id == null
                ? null
                : String.valueOf(id);
    }

    @Override
    public Instant getEntityIntegrationVersion() {
        return integrationVersion;
    }

    /**
     * Используется для отображения отформатированных данных танкера в рамках РМ Танкерные номинации.<br>
     * Данные для отображения формируются в {@code TankerloadsReportQueryImpl}.
     * <br>
     * @return Форматированное отображение танкера с английским наименованием.
     */
    public String getDisplayName() {
        return getDisplayName(englishName);
    }

    public String getDisplayName(String tankerName) {
        if (imo != null) {
            return String.format("%s (IMO %d)", tankerName, imo);
        }
        if (mmsi != null) {
            return String.format("%s (MMSI %d)", tankerName, mmsi);
        }
        return tankerName;
    }
}
