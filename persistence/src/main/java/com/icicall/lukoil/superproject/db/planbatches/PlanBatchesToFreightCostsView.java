package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.db.tables.PlanBatches;
import com.icicall.lukoil.superproject.db.tables.ShippingDocuments;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;

import java.math.BigDecimal;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static org.jooq.impl.DSL.selectOne;

public class PlanBatchesToFreightCostsView {

    public static Select<? extends Record> getFreightCosts(
            @NonNull Field<Integer> id,
            Table<? extends Record> currentPaymentAssignmentRequestStatus,
            Table<? extends Record> currentRouteTelegramRequestStatus,
            Select<? extends Record> currentRequestStatus,
            Field<BigDecimal> receiptVolume) {

        final var shippingDocuments = SHIPPING_DOCUMENTS.as("shipping_doc_1");
        final var planBatches = PLAN_BATCHES.as("plan_batches_1");

        Condition condition = buildCondition(
                id,
                currentPaymentAssignmentRequestStatus,
                currentRouteTelegramRequestStatus,
                currentRequestStatus,
                receiptVolume,
                planBatches,
                shippingDocuments);

        return selectOne()
                .from(planBatches)
                .join(shippingDocuments).on(planBatches.SHIPPING_DOCUMENT_ID.eq(shippingDocuments.ID))
                .where(condition);
    }

    public static Condition buildCondition(@NonNull Field<Integer> id,
                                           Table<? extends Record> currentPaymentAssignmentRequestStatus,
                                           Table<? extends Record> currentRouteTelegramRequestStatus,
                                           Select<? extends Record> currentRequestStatus,
                                           Field<BigDecimal> receiptVolume,
                                           PlanBatches planBatches,
                                           ShippingDocuments shippingDocuments) {

        return shippingDocuments.DELETED.isFalse()
                .and(planBatches.ID.eq(id))
                .and(shippingDocuments.PAYMENT_ASSIGNMENT_NUMBER.isNotNull())
                .and(shippingDocuments.PAYMENT_ASSIGNMENT_DATE.isNotNull())
                .and(shippingDocuments.ROUTE_TELEGRAM_NUMBER.isNotNull())
                .and(shippingDocuments.ROUTE_TELEGRAM_DATE.isNotNull())
                .and(receiptVolume.isNotNull()
                        .and(receiptVolume.gt(BigDecimal.ZERO)))
                .and(currentRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name()))
                .and(currentPaymentAssignmentRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name()))
                .and(currentRouteTelegramRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name()));
    }
}
