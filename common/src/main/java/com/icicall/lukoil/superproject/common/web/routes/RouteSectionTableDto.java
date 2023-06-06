package com.icicall.lukoil.superproject.common.web.routes;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteSectionTableDto implements Serializable {
    CounterpartyDto serviceProvider;
    List<RouteSectionDto> routeSections;
}
