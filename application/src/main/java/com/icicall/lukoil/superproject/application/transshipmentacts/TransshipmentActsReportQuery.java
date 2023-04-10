package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface TransshipmentActsReportQuery {

    List<CargoMovementReportDto> perform(@NotNull CargoMovementSearchCriteria searchCriteria);
}
