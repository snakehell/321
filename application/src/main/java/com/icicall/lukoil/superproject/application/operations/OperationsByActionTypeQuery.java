package com.icicall.lukoil.superproject.application.operations;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface OperationsByActionTypeQuery {

    Optional<Operation> perform(@NonNull ActionType actionType, UUID businessOperationIds);
}
