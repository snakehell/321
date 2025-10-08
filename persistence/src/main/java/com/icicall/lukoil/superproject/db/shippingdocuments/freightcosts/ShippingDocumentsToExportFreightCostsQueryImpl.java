package com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.ShippingDocumentsToExportFreightCostsQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.db.Constants;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.SelectConditionStep;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_EVENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_STATUSES;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts.PlanBatchReceiptView.buildReceiptVolume;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentsToExportFreightCostsQueryImpl implements ShippingDocumentsToExportFreightCostsQuery {
    Jooq jooq;

    @Override
    public List<ShippingDocument> perform(LocalDate since, LocalDate till) {
        final var pipeTransportationValues = buildPipeTransportationValues(SHIPPING_DOCUMENTS.ID);
        final var receiptVolume = field("receipt_volume", BigDecimal.class);
        final var receiptSuccessfullyTransferred = field("receipt_successfully_transferred", Boolean.class);
        final var receiptVolumeValues = buildReceiptVolume(
                receiptVolume, receiptSuccessfullyTransferred, PLAN_BATCHES.ID);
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
        final var freightCostsExist = field("freight_costs_exist", Boolean.class);
        final var freightCostsExistQuery = FreightCostsInfoView.buildPresenceCheckQuery(
                SHIPPING_DOCUMENTS.ID, freightCostsExist);
        final var freightCostsExistCondition = FreightCostsInfoView.buildPresenceCheckCondition(
                freightCostsExist, SHIPPING_DOCUMENTS);

        Condition condition = SHIPPING_DOCUMENTS.DELETED.isFalse()
                .and(PLAN_BATCHES.DELETED.isFalse())
                .and(not(freightCostsExistCondition)
                        .or(notExists(buildShippingDocumentEventCondition())))
                .and(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER.isNotNull())
                .and(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_DATE.isNotNull())
                .and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.isNotNull())
                .and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE.isNotNull())
                .and(SHIPPING_DOCUMENT_STATUSES.CODE.in(List.of(Constants.ShippingDocumentStatuses.SHIPPING,
                        Constants.ShippingDocumentStatuses.SHIPPED,
                        Constants.ShippingDocumentStatuses.COMPLETED,
                        Constants.ShippingDocumentStatuses.VOLUME_CHANGED)))
                .and(pipeTransportationValues.field(TAIL_VALUE).eq(receiptVolumeValues.field(receiptVolume)))
                .and(receiptVolumeValues.field(receiptSuccessfullyTransferred).isTrue())
                .and(currentPaymentAssignmentRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name()))
                .and(currentRouteTelegramRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name()));

        if (since != null) {
            condition = condition.and(SHIPPING_DOCUMENTS.SHIPPING_PERIOD.ge(since));
        }
        if (till != null) {
            condition = condition.and(SHIPPING_DOCUMENTS.SHIPPING_PERIOD.le(till));
        }

        final var query = jooq.create()
                .select(SHIPPING_DOCUMENTS.asterisk())
                .from(PLAN_BATCHES)
                .join(SHIPPING_DOCUMENTS).on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .join(SHIPPING_DOCUMENT_STATUSES).on(SHIPPING_DOCUMENTS.STATUS_ID.eq(SHIPPING_DOCUMENT_STATUSES.ID))
                .crossApply(pipeTransportationValues)
                .crossApply(receiptVolumeValues)
                .crossApply(currentPaymentAssignmentRequestStatus)
                .crossApply(currentRouteTelegramRequestStatus)
                .crossApply(freightCostsExistQuery)
                .where(condition);
        return jooq.fetch(query, ShippingDocument.class);
    }

    private SelectConditionStep<? extends Record> buildShippingDocumentEventCondition() {
        Condition freightCostsActiveEvent = SHIPPING_DOCUMENT_EVENTS.DATA_FLOW.eq(DataFlow.FREIGHT_COSTS.name())
                .and(SHIPPING_DOCUMENT_EVENTS.EVENT_STATUS.eq(ShippingDocumentEventStatus.ACTIVE.name()));

        Condition paymentAssignmentDisabledEvent =
                SHIPPING_DOCUMENT_EVENTS.DATA_FLOW.eq(DataFlow.PAYMENT_ASSIGNMENTS.name())
                        .and(SHIPPING_DOCUMENT_EVENTS.EVENT_STATUS.eq(ShippingDocumentEventStatus.DISABLED.name()));

        Condition routeTelegramDisabledEvent = SHIPPING_DOCUMENT_EVENTS.DATA_FLOW.eq(DataFlow.ROUTE_TELEGRAMS.name())
                .and(SHIPPING_DOCUMENT_EVENTS.EVENT_STATUS.eq(ShippingDocumentEventStatus.DISABLED.name()));

        return selectOne()
                .from(SHIPPING_DOCUMENT_EVENTS)
                .where(SHIPPING_DOCUMENTS.EXTERNAL_CODE.eq(SHIPPING_DOCUMENT_EVENTS.SHIPPING_DOCUMENT_EXTERNAL_CODE)
                        .and(SHIPPING_DOCUMENT_EVENTS.EVENT_TYPE
                                .eq(ShippingDocumentEventType.INTEGRATION_REQUEST.name()))
                        .and(freightCostsActiveEvent
                                .or(paymentAssignmentDisabledEvent)
                                .or(routeTelegramDisabledEvent)));
    }
}
