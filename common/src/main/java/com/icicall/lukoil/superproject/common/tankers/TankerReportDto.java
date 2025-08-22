package com.icicall.lukoil.superproject.common.tankers;

import com.icicall.lukoil.superproject.common.HistoricallyNamed;
import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerReportDto implements Serializable, Identifiable<Integer>, HistoricallyNamed {
    @EqualsAndHashCode.Include
    Integer id;
    Instant integrationVersion;
    Integer imo;
    Integer mmsi;
    String englishName;
    String name;
    String type;
    BigDecimal dwt;
    String owner;
    boolean deleted;
    boolean selected;
    boolean foundByHistoryName;

    public TankerDto toExportEntity() {
        return TankerDto.builder()
                .id(id)
                .integrationVersion(integrationVersion)
                .build();
    }
}
