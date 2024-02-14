package com.icicall.lukoil.superproject.application.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import lombok.NonNull;

public interface CargoMovementPrintedFormQuery {

    CargoMovementPrintedForm perform(@NonNull CargoMovementSearchCriteria searchCriteria);
}
