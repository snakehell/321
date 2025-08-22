package com.icicall.lukoil.superproject.common.web.counterparties;

import com.icicall.lukoil.superproject.common.HistoricallyNamed;
import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CounterpartyReportDto implements Serializable, Identifiable<UUID>, HistoricallyNamed {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    boolean active;
    boolean foundByHistoryName;
    String countryName;
}
