package com.icicall.lukoil.superproject.application.userrestrictions;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class UserRestrictionsDocumentParams {
    UUID producerId;
    CargoType cargoType;
}
