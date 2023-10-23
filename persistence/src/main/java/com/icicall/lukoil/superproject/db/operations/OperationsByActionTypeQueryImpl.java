package com.icicall.lukoil.superproject.db.operations;

import com.icicall.lukoil.superproject.application.operations.OperationsByActionTypeQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.OperationConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTION_TYPE_SETTINGS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OperationsByActionTypeQueryImpl implements OperationsByActionTypeQuery {
    Jooq jooq;

    @Override
    public Optional<Operation> perform(@NonNull ActionType actionType, UUID businessOperationId) {
        val operationConverter = new OperationConverter();

        return jooq.create()
                .select(TRANSSHIPMENT_ACTION_TYPE_SETTINGS.OPERATION)
                .from(TRANSSHIPMENT_ACTION_TYPE_SETTINGS)
                .where(TRANSSHIPMENT_ACTION_TYPE_SETTINGS.ACTION_TYPE.eq(actionType.name())
                        .and(TRANSSHIPMENT_ACTION_TYPE_SETTINGS.BUSINESS_OPERATION_ID.eq(businessOperationId)
                                .or(TRANSSHIPMENT_ACTION_TYPE_SETTINGS.BUSINESS_OPERATION_ID.isNull())))
                .orderBy(TRANSSHIPMENT_ACTION_TYPE_SETTINGS.BUSINESS_OPERATION_ID.asc().nullsLast())
                .limit(1)
                .fetchOptional(r -> r.get(TRANSSHIPMENT_ACTION_TYPE_SETTINGS.OPERATION, operationConverter));
    }
}
