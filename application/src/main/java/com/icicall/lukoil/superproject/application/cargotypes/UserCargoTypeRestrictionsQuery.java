package com.icicall.lukoil.superproject.application.cargotypes;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;

import javax.validation.constraints.NotBlank;
import java.util.List;

public interface UserCargoTypeRestrictionsQuery {

    List<CargoType> perform(@NotBlank String username);
}
