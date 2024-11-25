package com.icicall.lukoil.superproject.application.customcargodeclarations;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.LinkedCustomCargoDeclarationDto;
import lombok.NonNull;

import java.util.List;
import java.util.UUID;

public interface LinkedCustomCargoDeclarationQuery {
    List<LinkedCustomCargoDeclarationDto> perform(@NonNull UUID documentId);
}
