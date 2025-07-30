package com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.math.BigDecimal;
import java.util.ArrayList;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.domain.main.Approval.Status.DRAFT;
import static org.jooq.impl.DSL.boolAnd;
import static org.jooq.impl.DSL.boolOr;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

public class PlanBatchReceiptView {

    public static Select<? extends Record> buildReceiptVolume(@NonNull Field<BigDecimal> receiptVolume,
                                                              @NonNull Field<Integer> planBatchId,
                                                              Field<Boolean> receiptSuccessfullyTransferred,
                                                              Field<Boolean> draftActsExist) {
        final var currentRequestStatus = buildCurrentRequestStatus(TRANSSHIPMENT_ACTS.ID.cast(String.class),
                TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP,
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACTS);

        final var positionUomVolume =
                when(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID), TRANSSHIPMENT_ACT_POSITIONS.VALUE)
                        .otherwise(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE);

        final var fields = new ArrayList<Field<?>>();

        fields.add(sum(positionUomVolume).as(receiptVolume));

        if (receiptSuccessfullyTransferred != null) {
            fields.add(coalesce(boolAnd(currentRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name())), false)
                    .as(receiptSuccessfullyTransferred));
        }

        if (draftActsExist != null) {
            fields.add(boolOr(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(DRAFT.name())).as(draftActsExist));
        }

        Condition actTransferStatusCondition;

        if (receiptSuccessfullyTransferred != null) {
            actTransferStatusCondition = currentRequestStatus.field(STATUS).isNotNull();
        } else {
            actTransferStatusCondition = noCondition();
        }

        return select(fields)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(UOMS).on(UOMS.CODE.eq(TON))
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS).on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID)
                        .and(UOMS.ID.eq(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID)))
                .outerApply(currentRequestStatus)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(planBatchId)
                        .and(SHIPMENT_CONDITIONS.CODE.eq(PIPE))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                        .and(actTransferStatusCondition));
    }

    public static Select<? extends Record> buildReceiptVolume(Field<BigDecimal> receiptVolume,
                                                              Field<Boolean> receiptSuccessfullyTransferred,
                                                              Field<Integer> planBatchId) {
        return buildReceiptVolume(receiptVolume, planBatchId, receiptSuccessfullyTransferred, null);
    }
}
