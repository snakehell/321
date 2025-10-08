package com.icicall.lukoil.superproject.db.shippingdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentsToExportRouteTelegramsQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.SelectConditionStep;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCH_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_EVENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_TEXTS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentsToExportRouteTelegramsQueryImpl implements ShippingDocumentsToExportRouteTelegramsQuery {
    Jooq jooq;

    @Override
    public List<ShippingDocument> perform(LocalDate since, LocalDate till) {
        final var currentPlanBatchRequestStatus =
                buildCurrentRequestStatus(PLAN_BATCHES.ID.cast(String.class),
                        PLAN_BATCHES.INTEGRATION_VERSION,
                        PLAN_BATCH_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.PLAN_BATCHES);

        final var currentPaymentAssignmentRequestStatus =
                buildCurrentRequestStatus(SHIPPING_DOCUMENTS.ID.cast(String.class),
                        inline(null, INTEGRATION_REQUEST_ENTITIES.ENTITY_INTEGRATION_VERSION),
                        SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES,
                        DataFlow.PAYMENT_ASSIGNMENTS)
                        .asTable("payment_assignment_transfer_status");

        Condition condition = SHIPPING_DOCUMENTS.DELETED.isFalse()
                .and(SHIPPING_DOCUMENTS.EXTERNAL_CODE.isNotNull())
                .and(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER.isNotNull())
                .and(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_DATE.isNotNull())
                .and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.isNotNull())
                .and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE.isNotNull())
                .and(PLAN_BATCHES.DELETED.isFalse())
                .and(currentPlanBatchRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name()))
                .and(currentPaymentAssignmentRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name()))
                .and(notExists(buildShippingDocumentEventCondition()))
                .and(exists(buildRouteTelegramDocumentCondition()));

        if (since != null) {
            condition = condition.and(SHIPPING_DOCUMENTS.SHIPPING_PERIOD.ge(since));
        }
        if (till != null) {
            condition = condition.and(SHIPPING_DOCUMENTS.SHIPPING_PERIOD.le(till));
        }

        final var query = jooq.create()
                .select(SHIPPING_DOCUMENTS.asterisk())
                .from(SHIPPING_DOCUMENTS)
                .join(PLAN_BATCHES).on(SHIPPING_DOCUMENTS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .crossApply(currentPlanBatchRequestStatus)
                .crossApply(currentPaymentAssignmentRequestStatus)
                .where(condition);
        return jooq.fetch(query, ShippingDocument.class);
    }

    private SelectConditionStep<? extends Record> buildShippingDocumentEventCondition() {
        Condition routeTelegramActiveEvent = SHIPPING_DOCUMENT_EVENTS.DATA_FLOW.eq(DataFlow.ROUTE_TELEGRAMS.name())
                .and(SHIPPING_DOCUMENT_EVENTS.EVENT_STATUS.eq(ShippingDocumentEventStatus.ACTIVE.name()));

        Condition paymentAssignmentDisabledEvent =
                SHIPPING_DOCUMENT_EVENTS.DATA_FLOW.eq(DataFlow.PAYMENT_ASSIGNMENTS.name())
                        .and(SHIPPING_DOCUMENT_EVENTS.EVENT_STATUS.eq(ShippingDocumentEventStatus.DISABLED.name()));

        return selectOne()
                .from(SHIPPING_DOCUMENT_EVENTS)
                .where(SHIPPING_DOCUMENTS.EXTERNAL_CODE.eq(SHIPPING_DOCUMENT_EVENTS.SHIPPING_DOCUMENT_EXTERNAL_CODE)
                        .and(SHIPPING_DOCUMENT_EVENTS.EVENT_TYPE
                                .eq(ShippingDocumentEventType.INTEGRATION_REQUEST.name()))
                        .and(routeTelegramActiveEvent.or(paymentAssignmentDisabledEvent)));
    }

    private SelectConditionStep<Record> buildRouteTelegramDocumentCondition() {
        return select()
                .from(SHIPPING_DOCUMENT_TEXTS)
                .where(SHIPPING_DOCUMENTS.ID.eq(SHIPPING_DOCUMENT_TEXTS.SHIPPING_DOCUMENT_ID)
                        .and(SHIPPING_DOCUMENT_TEXTS.DOCUMENT_HEADER_ID.isNotNull())
                        .and(SHIPPING_DOCUMENT_TEXTS.TYPE.eq(DocumentText.Type.ROUTE_TELEGRAM.name())));
    }
}
