package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchToExportFreightCostsQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesToFreightCostsView.buildCondition;
import static com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts.PlanBatchReceiptView.buildReceiptVolume;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static org.jooq.impl.DSL.coerce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchToExportFreightCostsQueryImpl implements PlanBatchToExportFreightCostsQuery {

    Jooq jooq;

    @Override
    public Optional<ShippingDocument> perform(Integer planBatchId) {
        final var receiptVolume = field("receipt_volume", BigDecimal.class);
        final var receiptSuccessfullyTransferred = field("receipt_successfully_transferred", Boolean.class);
        final var receiptVolumeValues = buildReceiptVolume(
                receiptVolume, receiptSuccessfullyTransferred, PLAN_BATCHES.ID).asTable("receipt_volume");
        final var currentRequestStatus = getCurrentRequestStatus();
        final var currentPaymentAssignmentRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.PAYMENT_ASSIGNMENTS)
                        .asTable("payment_assignment_transfer_status");
        final var currentRouteTelegramRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.ROUTE_TELEGRAMS)
                        .asTable("route_telegram_transfer_status");

        Condition condition = buildCondition(
                coerce(planBatchId, Integer.class),
                currentPaymentAssignmentRequestStatus,
                currentRouteTelegramRequestStatus,
                currentRequestStatus,
                receiptVolumeValues.field(receiptVolume),
                PLAN_BATCHES,
                SHIPPING_DOCUMENTS)
                .and(receiptVolumeValues.field(receiptSuccessfullyTransferred).isTrue());

        final var query = jooq.create()
                .select(SHIPPING_DOCUMENTS.asterisk())
                .from(PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS).on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .outerApply(currentRequestStatus)
                .crossApply(receiptVolumeValues)
                .crossApply(currentPaymentAssignmentRequestStatus)
                .crossApply(currentRouteTelegramRequestStatus)
                .where(condition);
        return jooq.fetchOptional(query, ShippingDocument.class);
    }
}
