package com.icicall.lukoil.superproject.application.cargoacceptance;

import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeReportDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface CargoAcceptanceTypeReportQuery {
    List<CargoAcceptanceTypeReportDto> perform(@NonNull CargoAcceptanceTypeSearchCriteria searchCriteria);
}
