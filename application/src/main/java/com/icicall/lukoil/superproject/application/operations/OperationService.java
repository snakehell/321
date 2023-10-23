package com.icicall.lukoil.superproject.application.operations;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OperationService {
    OperationsByActionTypeQuery operationsByActionTypeQuery;

    public Operation getOperationByActionType(@NonNull ActionType actionType, UUID businessOperationId) {
        return operationsByActionTypeQuery.perform(actionType, businessOperationId)
                .orElseThrow(() -> new NoSuchElementException("No entity found with action type " + actionType.name()));
    }
}
