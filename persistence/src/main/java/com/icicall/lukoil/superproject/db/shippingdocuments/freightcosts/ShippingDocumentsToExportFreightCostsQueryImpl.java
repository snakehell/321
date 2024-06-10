package com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.ShippingDocumentsToExportFreightCostsQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.db.Constants;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.TAIL_VALUE;
import static com.icicall.lukoil.superproject.db.planbatches.PipeTransportationValuesView.buildPipeTransportationValues;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static org.jooq.impl.DSL.boolAnd;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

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
        final var receiptVolumeValues = buildReceiptVolume(receiptVolume, receiptSuccessfullyTransferred);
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

        Condition condition = SHIPPING_DOCUMENTS.DELETED.isFalse()
                .and(SHIPPING_DOCUMENTS.CLOSURE_QUANTITY.isNull())
                .and(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_NUMBER.isNotNull())
                .and(SHIPPING_DOCUMENTS.PAYMENT_ASSIGNMENT_DATE.isNotNull())
                .and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.isNotNull())
                .and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_DATE.isNotNull())
                .and(SHIPPING_DOCUMENT_STATUSES.CODE.in(List.of(Constants.ShippingDocumentStatuses.SHIPPING,
                        Constants.ShippingDocumentStatuses.SHIPPED,
                        Constants.ShippingDocumentStatuses.COMPLETED,
                        Constants.ShippingDocumentStatuses.VOLUME_CHANGED)))
                .and(PLAN_BATCHES.DELETED.isFalse())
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
                .from(SHIPPING_DOCUMENTS)
                .join(SHIPPING_DOCUMENT_STATUSES).on(SHIPPING_DOCUMENTS.STATUS_ID.eq(SHIPPING_DOCUMENT_STATUSES.ID))
                .join(PLAN_BATCHES).on(SHIPPING_DOCUMENTS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .crossApply(pipeTransportationValues)
                .crossApply(receiptVolumeValues)
                .crossApply(currentPaymentAssignmentRequestStatus)
                .crossApply(currentRouteTelegramRequestStatus)
                .where(condition);
        return jooq.fetch(query, ShippingDocument.class);
    }

    private Select<? extends Record> buildReceiptVolume(Field<BigDecimal> receiptVolume,
                                                        Field<Boolean> receiptSuccessfullyTransferred) {
        final var currentRequestStatus = buildCurrentRequestStatus(TRANSSHIPMENT_ACTS.ID.cast(String.class),
                TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP,
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACTS);

        final var positionUomVolume = when(
                    TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID), TRANSSHIPMENT_ACT_POSITIONS.VALUE)
                .otherwise(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.VALUE);

        return select(sum(positionUomVolume).as(receiptVolume),
                    boolAnd(currentRequestStatus.field(STATUS).eq(TransferStatus.SUCCESS.name()))
                            .as(receiptSuccessfullyTransferred))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(UOMS).on(UOMS.CODE.eq(TON))
                .join(TRANSSHIPMENT_ACTS).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(SHIPMENT_CONDITIONS).on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(TRANSSHIPMENT_ACT_POSITION_AMOUNTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.POSITION_ID)
                            .and(UOMS.ID.eq(TRANSSHIPMENT_ACT_POSITION_AMOUNTS.UOM_ID)))
                .crossApply(currentRequestStatus)
                .where(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(SHIPPING_DOCUMENTS.PLAN_BATCH_ID)
                        .and(SHIPMENT_CONDITIONS.CODE.eq(PIPE))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse()));
    }
}
