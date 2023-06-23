package com.icicall.lukoil.superproject.application.tariffs;

import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface TariffsReportQuery {
    List<TariffReportDto> perform(@NotNull TariffReportSearchCriteria searchCriteria);
}
